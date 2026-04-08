package com.zhangrichard.where.controller;

import com.zhangrichard.where.dto.ProductWriteForm;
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
            @ModelAttribute ProductWriteForm form,
            @RequestPart(value = "cover", required = false) MultipartFile cover) {
        Product product = toProduct(form);
        return productService.save(product, emptyToNull(cover));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Product update(
            @PathVariable Long id,
            @ModelAttribute ProductWriteForm form,
            @RequestPart(value = "cover", required = false) MultipartFile cover) {
        Product product = toProduct(form);
        boolean removeCover = Boolean.TRUE.equals(form.getRemoveCover());
        return productService.update(id, product, emptyToNull(cover), removeCover);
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

    private static Product toProduct(ProductWriteForm f) {
        Product p = new Product();
        p.setCategoryId(f.getCategoryId());
        p.setName(f.getName());
        p.setDescription(blankToNull(f.getDescription()));
        p.setProductType(requireProductType(f.getProductType()));
        p.setStatus(requireStatus(f.getStatus()));
        p.setUrl(blankToNull(f.getUrl()));
        p.setSortOrder(parseSortOrder(f.getSortOrder()));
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
