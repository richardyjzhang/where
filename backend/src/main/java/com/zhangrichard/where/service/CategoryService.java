package com.zhangrichard.where.service;

import com.zhangrichard.where.entity.Category;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    public List<Category> tree() {
        return List.of();
    }

    public Category save(Category category) {
        return category;
    }

    public Category update(Long id, Category category) {
        return category;
    }

    public void delete(Long id) {
        // TODO
    }
}
