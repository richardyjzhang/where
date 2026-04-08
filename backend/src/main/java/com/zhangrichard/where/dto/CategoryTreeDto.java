package com.zhangrichard.where.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryTreeDto {
    private Long id;
    private String name;
    private Long parentId;
    private Integer sortOrder;
    private String icon;
    private List<CategoryTreeDto> children = new ArrayList<>();
}
