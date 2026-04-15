package com.zhangrichard.where.service;

import com.zhangrichard.where.dto.ChatRequest;
import com.zhangrichard.where.entity.SiteConfig;
import com.zhangrichard.where.repository.SiteConfigRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.Disposable;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiChatService {

    private static final String SILICONFLOW_BASE = "https://api.siliconflow.cn";
    private static final String DEFAULT_MODEL = "deepseek-ai/DeepSeek-V3";

    private final SiteConfigRepository siteConfigRepository;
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

        SseEmitter emitter = new SseEmitter(120_000L);

        List<Map<String, String>> msgList = messages.stream()
                .map(m -> Map.of("role", m.role(), "content", m.content()))
                .toList();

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
}
