package com.zhangrichard.where.controller;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zhangrichard.where.entity.Category;
import com.zhangrichard.where.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public Category create(@RequestBody Category category) {
        return categoryService.save(category);
    }

    @PutMapping("/{id}")
    public Category update(@PathVariable Long id, @RequestBody ObjectNode body) {
        return categoryService.update(id, body);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        categoryService.delete(id);
    }

    @PutMapping("/reorder")
    public void reorder(@RequestBody List<Map<String, Long>> items) {
        categoryService.reorder(items);
    }
}
