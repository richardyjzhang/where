package com.zhangrichard.where.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserItemDto {
    private Long id;
    private String username;
    private String nickname;
    private boolean admin;
    private LocalDateTime createdAt;
}
