package com.zhangrichard.where.controller;

import com.zhangrichard.where.dto.UserItemDto;
import com.zhangrichard.where.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    /** 按创建时间升序 */
    @GetMapping
    public List<UserItemDto> list() {
        return userService.listAllOrderByCreatedAtAsc();
    }
}
