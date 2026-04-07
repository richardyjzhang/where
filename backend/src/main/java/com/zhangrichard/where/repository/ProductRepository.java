package com.zhangrichard.where.repository;

import com.zhangrichard.where.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
