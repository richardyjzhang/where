package com.zhangrichard.where.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.zhangrichard.where.entity.User;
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
    public List<User> list() {
        return userService.listAllOrderByCreatedAtAsc();
    }

    @PostMapping
    public User create(@RequestBody User body) {
        return userService.create(body);
    }

    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody User body) {
        return userService.update(id, body, StpUtil.getLoginIdAsLong());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.delete(id, StpUtil.getLoginIdAsLong());
    }
}
