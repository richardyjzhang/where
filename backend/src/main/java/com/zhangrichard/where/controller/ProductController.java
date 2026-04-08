package com.zhangrichard.where.controller;

import com.zhangrichard.where.entity.Product;
import com.zhangrichard.where.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<Product> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        return productService.list(categoryId, type, status);
    }

    /** 产品封面：按 id 解析库中路径，不在 URL 中暴露存储文件名 */
    @GetMapping("/{id}/cover")
    public ResponseEntity<?> coverByProductId(@PathVariable Long id) {
        return productService.serveProductCover(id);
    }
}
