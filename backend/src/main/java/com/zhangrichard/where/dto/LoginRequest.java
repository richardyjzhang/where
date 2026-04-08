package com.zhangrichard.where.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    /** SHA-256("admin"+明文) 小写十六进制 */
    private String passwordHash;
}
