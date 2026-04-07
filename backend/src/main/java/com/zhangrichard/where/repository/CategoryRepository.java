package com.zhangrichard.where.repository;

import com.zhangrichard.where.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
