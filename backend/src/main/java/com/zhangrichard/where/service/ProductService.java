package com.zhangrichard.where.service;

import com.zhangrichard.where.entity.Product;
import com.zhangrichard.where.entity.ProductStatus;
import com.zhangrichard.where.entity.ProductType;
import com.zhangrichard.where.repository.CategoryRepository;
import com.zhangrichard.where.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;
    private final FileService fileService;

    @Transactional(readOnly = true)
    public List<Product> list(Long categoryId, String typeStr, String statusStr) {
        List<Long> categoryIds = categoryService.expandCategoryFilter(categoryId);
        ProductType typeFilter = parseType(typeStr);
        ProductStatus statusFilter = parseStatus(statusStr);

        Specification<Product> spec =
                (root, query, cb) -> {
                    List<Predicate> p = new ArrayList<>();
                    if (categoryIds != null) {
                        if (categoryIds.isEmpty()) {
                            p.add(cb.disjunction());
                        } else {
                            p.add(root.get("categoryId").in(categoryIds));
                        }
                    }
                    if (typeFilter != null) {
                        p.add(cb.equal(root.get("productType"), typeFilter));
                    }
                    if (statusFilter != null) {
                        p.add(cb.equal(root.get("status"), statusFilter));
                    }
                    if (p.isEmpty()) {
                        return cb.conjunction();
                    }
                    return cb.and(p.toArray(Predicate[]::new));
                };

        return productRepository.findAll(
                spec, Sort.by(Sort.Order.asc("sortOrder"), Sort.Order.asc("id")));
    }

    private static ProductType parseType(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return ProductType.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static ProductStatus parseStatus(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return ProductStatus.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Transactional
    public Product save(Product product, MultipartFile coverFile) {
        validateNew(product);
        normalize(product);
        if (coverFile != null && !coverFile.isEmpty()) {
            product.setCoverImage(fileService.storeProductImage(coverFile));
        }
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, Product patch, MultipartFile coverFile, boolean removeCover) {
        Product existing =
                productRepository
                        .findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "产品不存在"));
        if (patch.getCategoryId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择分类");
        }
        categoryRepository
                .findById(patch.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "分类不存在"));
        String name = patch.getName() == null ? "" : patch.getName().trim();
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "名称不能为空");
        }
        existing.setCategoryId(patch.getCategoryId());
        existing.setName(name);
        existing.setDescription(blankToNull(patch.getDescription()));
        if (patch.getProductType() != null) {
            existing.setProductType(patch.getProductType());
        }
        if (patch.getStatus() != null) {
            existing.setStatus(patch.getStatus());
        }
        existing.setUrl(blankToNull(patch.getUrl()));
        existing.setLoginInfo(blankToNull(patch.getLoginInfo()));
        existing.setSortOrder(patch.getSortOrder());

        if (coverFile != null && !coverFile.isEmpty()) {
            fileService.deleteIfManaged(existing.getCoverImage());
            existing.setCoverImage(fileService.storeProductImage(coverFile));
        } else if (removeCover) {
            fileService.deleteIfManaged(existing.getCoverImage());
            existing.setCoverImage(null);
        }

        return productRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Product existing =
                productRepository
                        .findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "产品不存在"));
        fileService.deleteIfManaged(existing.getCoverImage());
        productRepository.deleteById(id);
    }

    /**
     * 按产品 id 提供封面：本地文件则返回内容；若为 http(s) 外链则 302 跳转。
     */
    @Transactional(readOnly = true)
    public ResponseEntity<?> serveProductCover(Long productId) {
        Product p =
                productRepository
                        .findById(productId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String stored = p.getCoverImage();
        if (stored == null || stored.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String s = stored.trim();
        if (s.startsWith("http://") || s.startsWith("https://")) {
            return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(s)).build();
        }
        String rel = FileService.toRelativeUnderRootOrNull(s);
        if (rel == null || !rel.startsWith("products/")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String filename = rel.substring("products/".length());
        Resource body =
                fileService
                        .getProductImageResource(filename)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        MediaType mediaType = fileService.probeImageMediaType(filename);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
                .body(body);
    }

    private void validateNew(Product product) {
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请求体不能为空");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "名称不能为空");
        }
        if (product.getCategoryId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择分类");
        }
        categoryRepository
                .findById(product.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "分类不存在"));
    }

    private static void normalize(Product product) {
        product.setName(product.getName().trim());
        product.setDescription(blankToNull(product.getDescription()));
        product.setCoverImage(blankToNull(product.getCoverImage()));
        product.setUrl(blankToNull(product.getUrl()));
        product.setLoginInfo(blankToNull(product.getLoginInfo()));
        if (product.getProductType() == null) {
            product.setProductType(ProductType.STANDARD_DELIVERY);
        }
        if (product.getStatus() == null) {
            product.setStatus(ProductStatus.AVAILABLE);
        }
    }

    private static String blankToNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim();
    }
}
