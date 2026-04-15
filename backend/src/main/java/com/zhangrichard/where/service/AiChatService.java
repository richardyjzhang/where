package com.zhangrichard.where.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zhangrichard.where.dto.ChatRequest;
import com.zhangrichard.where.entity.Category;
import com.zhangrichard.where.entity.Product;
import com.zhangrichard.where.entity.ProductType;
import com.zhangrichard.where.entity.SiteConfig;
import com.zhangrichard.where.repository.CategoryRepository;
import com.zhangrichard.where.repository.ProductRepository;
import com.zhangrichard.where.repository.SiteConfigRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.Disposable;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiChatService {

    private static final String SILICONFLOW_BASE = "https://api.siliconflow.cn";
    private static final String DEFAULT_MODEL = "deepseek-ai/DeepSeek-V3";

    private static final String SYSTEM_PROMPT_PREFIX = """
            你是一个企业产品展示系统的AI助手。下方JSON是系统中所有产品与项目案例的数据。
            规则：
            - 仅根据下方数据回答问题，不要编造不存在的产品或案例
            - 如果用户询问的内容不在数据范围内，礼貌地告知
            - 回答简洁明了，可使用列表和Markdown格式
            - "标准交付"指可复用的标准化产品，"项目案例"指具体落地的实施项目
            数据：""";

    private final SiteConfigRepository siteConfigRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;
    private WebClient webClient;

    @PostConstruct
    void init() {
        webClient = WebClient.builder()
                .baseUrl(SILICONFLOW_BASE)
                .codecs(c -> c.defaultCodecs().maxInMemorySize(2 * 1024 * 1024))
                .build();
    }

    public SseEmitter chat(List<ChatRequest.ChatMessage> messages) {
        SiteConfig cfg = siteConfigRepository.findById(SiteConfig.SINGLE_ID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "系统配置未初始化"));

        String apiKey = cfg.getAiApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "AI 助手未配置 API Key");
        }

        String model = cfg.getAiModel();
        if (model == null || model.isBlank()) {
            model = DEFAULT_MODEL;
        }

        String systemPrompt = SYSTEM_PROMPT_PREFIX + buildProductDataJson();

        List<Map<String, String>> msgList = new ArrayList<>();
        msgList.add(Map.of("role", "system", "content", systemPrompt));
        for (ChatRequest.ChatMessage m : messages) {
            if ("system".equals(m.role())) continue;
            msgList.add(Map.of("role", m.role(), "content", m.content()));
        }

        SseEmitter emitter = new SseEmitter(120_000L);

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", msgList,
                "stream", true,
                "enable_thinking", false
        );

        Disposable subscription = webClient.post()
                .uri("/v1/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .onStatus(status -> status.isError(), resp ->
                        resp.bodyToMono(String.class)
                                .map(b -> new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI 服务调用失败: " + b)))
                .bodyToFlux(String.class)
                .doOnNext(chunk -> {
                    try {
                        emitter.send(SseEmitter.event().data(chunk));
                    } catch (Exception ignored) {
                    }
                })
                .doOnError(err -> {
                    try {
                        emitter.send(SseEmitter.event().data("{\"error\":\"" + err.getMessage() + "\"}"));
                    } catch (Exception ignored) {
                    }
                    emitter.complete();
                })
                .doOnComplete(emitter::complete)
                .subscribe();

        emitter.onCompletion(subscription::dispose);
        emitter.onTimeout(subscription::dispose);

        return emitter;
    }

    private String buildProductDataJson() {
        List<Category> allCategories = categoryRepository.findAllByOrderBySortOrderAscIdAsc();
        Map<Long, String> catNameById = allCategories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
        Map<Long, Long> catParentById = allCategories.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.toMap(Category::getId, Category::getParentId));

        List<Product> products = productRepository.findAll(
                Sort.by(Sort.Order.asc("sortOrder"), Sort.Order.asc("id")));

        ArrayNode arr = objectMapper.createArrayNode();
        for (Product p : products) {
            ObjectNode node = objectMapper.createObjectNode();

            Long catId = p.getCategoryId();
            String catName = catNameById.getOrDefault(catId, "");
            Long parentId = catParentById.get(catId);
            String parentName = parentId != null ? catNameById.getOrDefault(parentId, "") : catName;
            String childName = parentId != null ? catName : null;

            node.put("主分类", parentName);
            if (childName != null) {
                node.put("子分类", childName);
            }
            node.put("名称", p.getName());
            if (p.getDescription() != null && !p.getDescription().isBlank()) {
                node.put("简介", p.getDescription());
            }
            node.put("类型", p.getProductType() == ProductType.STANDARD_DELIVERY ? "标准交付" : "项目案例");
            node.put("状态", "AVAILABLE".equals(p.getStatus().name()) ? "可用" : "维护中");

            arr.add(node);
        }

        try {
            return objectMapper.writeValueAsString(arr);
        } catch (Exception e) {
            return "[]";
        }
    }
}
