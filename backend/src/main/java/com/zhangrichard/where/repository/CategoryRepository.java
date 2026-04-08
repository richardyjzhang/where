package com.zhangrichard.where.repository;

import com.zhangrichard.where.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderBySortOrderAscIdAsc();

    List<Category> findByParentIdOrderBySortOrderAscIdAsc(Long parentId);
}
