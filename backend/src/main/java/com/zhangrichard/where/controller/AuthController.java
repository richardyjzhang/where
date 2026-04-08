package com.zhangrichard.where.controller;

import com.zhangrichard.where.dto.LoginRequest;
import com.zhangrichard.where.dto.LoginResponse;
import com.zhangrichard.where.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest body) {
        return authService.login(body);
    }

    @PostMapping("/logout")
    public void logout() {
        authService.logout();
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return authService.currentUser();
    }
}
