package com.zhangrichard.where.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    /** 父分类 id，null 表示顶层 */
    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "sort_order")
    private Integer sortOrder;

    /** 前端图标组件名，如 HomeOutline（@vicons/ionicons5 Outline） */
    private String icon;

    @Transient
    private List<Category> children = new ArrayList<>();
}
