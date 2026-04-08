package com.zhangrichard.where.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String username;
    private String nickname;
    private boolean admin;
}
