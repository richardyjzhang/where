package com.zhangrichard.where.dto;

import lombok.Data;

@Data
public class UserCreateRequest {
    private String username;
    private String nickname;
    private boolean admin;
}
