package com.zhangrichard.where.controller;

import com.zhangrichard.where.entity.Product;
import com.zhangrichard.where.entity.ProductStatus;
import com.zhangrichard.where.entity.ProductType;
import com.zhangrichard.where.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Product create(
            @RequestParam Long categoryId,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam String productType,
            @RequestParam String status,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) String loginInfo,
            @RequestParam(required = false) String sortOrder,
            @RequestPart(value = "cover", required = false) MultipartFile cover) {
        Product product = toProduct(categoryId, name, description, productType, status, url, loginInfo, sortOrder);
        return productService.save(product, emptyToNull(cover));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Product update(
            @PathVariable Long id,
            @RequestParam Long categoryId,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam String productType,
            @RequestParam String status,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) String loginInfo,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(required = false) Boolean removeCover,
            @RequestPart(value = "cover", required = false) MultipartFile cover) {
        Product product = toProduct(categoryId, name, description, productType, status, url, loginInfo, sortOrder);
        return productService.update(id, product, emptyToNull(cover), Boolean.TRUE.equals(removeCover));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }

    private static MultipartFile emptyToNull(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        return file;
    }

    private static Product toProduct(Long categoryId, String name, String description,
                                     String productType, String status, String url,
                                     String loginInfo, String sortOrder) {
        Product p = new Product();
        p.setCategoryId(categoryId);
        p.setName(name);
        p.setDescription(blankToNull(description));
        p.setProductType(requireProductType(productType));
        p.setStatus(requireStatus(status));
        p.setUrl(blankToNull(url));
        p.setLoginInfo(blankToNull(loginInfo));
        p.setSortOrder(parseSortOrder(sortOrder));
        return p;
    }

    private static String blankToNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim();
    }

    private static ProductType requireProductType(String s) {
        if (s == null || s.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择产品类型");
        }
        try {
            return ProductType.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "无效的产品类型");
        }
    }

    private static ProductStatus requireStatus(String s) {
        if (s == null || s.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择状态");
        }
        try {
            return ProductStatus.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "无效的状态");
        }
    }

    private static Integer parseSortOrder(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "排序须为整数");
        }
    }
}
