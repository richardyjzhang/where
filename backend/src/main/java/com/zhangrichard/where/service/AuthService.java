package com.zhangrichard.where.service;

import com.zhangrichard.where.dto.LoginResponse;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    /**
     * TODO: 动态密码校验、sa-token 登录
     */
    public LoginResponse login(Map<String, String> body) {
        return new LoginResponse(null, null, false);
    }

    public void logout() {
        // TODO
    }

    public Map<String, Object> currentUser() {
        return Map.of();
    }
}
