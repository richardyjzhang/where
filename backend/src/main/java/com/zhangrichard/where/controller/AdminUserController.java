package com.zhangrichard.where.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.zhangrichard.where.dto.UserCreateRequest;
import com.zhangrichard.where.dto.UserItemDto;
import com.zhangrichard.where.dto.UserUpdateRequest;
import com.zhangrichard.where.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping
    public UserItemDto create(@RequestBody UserCreateRequest body) {
        return userService.create(body);
    }

    @PutMapping("/{id}")
    public UserItemDto update(@PathVariable Long id, @RequestBody UserUpdateRequest body) {
        return userService.update(id, body, StpUtil.getLoginIdAsLong());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.delete(id, StpUtil.getLoginIdAsLong());
    }
}
