package com.zhangrichard.where.service;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zhangrichard.where.dto.CategoryTreeDto;
import com.zhangrichard.where.entity.Category;
import com.zhangrichard.where.repository.CategoryRepository;
import com.zhangrichard.where.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private static final int NAME_MAX = 255;
    private static final int ICON_MAX = 128;

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    /**
     * 用于产品列表按分类筛选：选顶级分类时包含其下所有子分类；选子分类时仅该 id。
     *
     * @return {@code null} 表示不按分类筛选；非 null 且为空表示无匹配分类
     */
    @Transactional(readOnly = true)
    public List<Long> expandCategoryFilter(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository
                .findById(categoryId)
                .map(
                        cat -> {
                            if (cat.getParentId() == null) {
                                List<Long> ids = new ArrayList<>();
                                ids.add(cat.getId());
                                for (Category ch :
                                        categoryRepository.findByParentIdOrderBySortOrderAscIdAsc(
                                                cat.getId())) {
                                    ids.add(ch.getId());
                                }
                                return ids;
                            }
                            return List.of(cat.getId());
                        })
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public List<CategoryTreeDto> tree() {
        List<Category> all = categoryRepository.findAllByOrderBySortOrderAscIdAsc();
        List<Category> roots = all.stream().filter(c -> c.getParentId() == null).toList();
        Map<Long, List<Category>> byParent =
                all.stream()
                        .filter(c -> c.getParentId() != null)
                        .collect(Collectors.groupingBy(Category::getParentId));
        List<CategoryTreeDto> out = new ArrayList<>();
        for (Category root : roots) {
            List<Category> children = byParent.getOrDefault(root.getId(), List.of());
            List<CategoryTreeDto> childDtos =
                    children.stream().map(this::toLeafDto).toList();
            out.add(toDto(root, childDtos));
        }
        return out;
    }

    @Transactional
    public Category save(Category category) {
        if (category == null) {
            throw badRequest("请求体不能为空");
        }
        validateName(category.getName());
        category.setIcon(normalizeIcon(category.getIcon()));
        if (category.getParentId() == null) {
            category.setParentId(null);
            if (category.getSortOrder() == null) {
                category.setSortOrder(0);
            }
            return categoryRepository.save(category);
        }
        Category parent =
                categoryRepository
                        .findById(category.getParentId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "父分类不存在"));
        if (parent.getParentId() != null) {
            throw badRequest("仅支持两级分类");
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        return categoryRepository.save(category);
    }

    @Transactional
    public Category update(Long id, ObjectNode body) {
        if (body == null || body.isNull()) {
            throw badRequest("请求体不能为空");
        }
        Category c =
                categoryRepository
                        .findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "分类不存在"));
        if (!body.has("name") || !body.get("name").isTextual()) {
            throw badRequest("名称不能为空");
        }
        String name = body.get("name").asText();
        validateName(name);
        c.setName(name.trim());
        if (body.has("sortOrder") && !body.get("sortOrder").isNull()) {
            c.setSortOrder(body.get("sortOrder").asInt());
        }
        if (body.has("icon")) {
            if (body.get("icon").isNull()) {
                c.setIcon(null);
            } else if (body.get("icon").isTextual()) {
                String raw = body.get("icon").asText();
                c.setIcon(raw.isBlank() ? null : normalizeIcon(raw));
            } else {
                throw badRequest("图标格式无效");
            }
        }
        return categoryRepository.save(c);
    }

    @Transactional
    public void delete(Long id) {
        Category c =
                categoryRepository
                        .findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "分类不存在"));
        List<Category> children = categoryRepository.findByParentIdOrderBySortOrderAscIdAsc(id);
        for (Category ch : children) {
            if (productRepository.countByCategoryId(ch.getId()) > 0) {
                throw conflict("子分类下存在产品，无法删除");
            }
        }
        for (Category ch : children) {
            categoryRepository.delete(ch);
        }
        if (productRepository.countByCategoryId(c.getId()) > 0) {
            throw conflict("该分类下存在产品，无法删除");
        }
        categoryRepository.delete(c);
    }

    private CategoryTreeDto toLeafDto(Category c) {
        return new CategoryTreeDto(
                c.getId(),
                c.getName(),
                c.getParentId(),
                c.getSortOrder(),
                c.getIcon(),
                List.of());
    }

    private CategoryTreeDto toDto(Category root, List<CategoryTreeDto> children) {
        return new CategoryTreeDto(
                root.getId(),
                root.getName(),
                root.getParentId(),
                root.getSortOrder(),
                root.getIcon(),
                new ArrayList<>(children));
    }

    private static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw badRequest("名称不能为空");
        }
        if (name.trim().length() > NAME_MAX) {
            throw badRequest("名称过长");
        }
    }

    /** null / 空串表示不设置图标；否则须为 ionicons5 Outline 图标名 */
    private static String normalizeIcon(String icon) {
        if (icon == null || icon.isBlank()) {
            return null;
        }
        String t = icon.trim();
        if (t.length() > ICON_MAX) {
            throw badRequest("图标名过长");
        }
        if (!t.endsWith("Outline")) {
            throw badRequest("图标须为 Outline 风格（名称以 Outline 结尾）");
        }
        return t;
    }

    private static ResponseStatusException badRequest(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }

    @Transactional
    public void reorder(List<Map<String, Long>> items) {
        if (items == null || items.isEmpty()) return;
        for (Map<String, Long> item : items) {
            Long id = item.get("id");
            Long sortOrder = item.get("sortOrder");
            if (id == null || sortOrder == null) continue;
            categoryRepository.findById(id).ifPresent(c -> {
                c.setSortOrder(sortOrder.intValue());
                categoryRepository.save(c);
            });
        }
    }

    private static ResponseStatusException conflict(String msg) {
        return new ResponseStatusException(HttpStatus.CONFLICT, msg);
    }
}
