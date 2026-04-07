package com.zhangrichard.where.service;

import com.zhangrichard.where.entity.Product;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    public List<Product> list(Long categoryId, String type) {
        return List.of();
    }

    public Product save(Product product) {
        return product;
    }

    public Product update(Long id, Product product) {
        return product;
    }

    public void delete(Long id) {
        // TODO
    }
}
