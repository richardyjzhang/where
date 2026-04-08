package com.zhangrichard.where.service;

import com.zhangrichard.where.dto.UserCreateRequest;
import com.zhangrichard.where.dto.UserItemDto;
import com.zhangrichard.where.dto.UserUpdateRequest;
import com.zhangrichard.where.entity.User;
import com.zhangrichard.where.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final int USERNAME_MAX = 64;
    private static final int NICKNAME_MAX = 128;

    private final UserRepository userRepository;

    public List<UserItemDto> listAllOrderByCreatedAtAsc() {
        return userRepository.findAllByOrderByCreatedAtAsc().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public UserItemDto create(UserCreateRequest req) {
        if (req == null) {
            throw badRequest("请求体不能为空");
        }
        String username = normalizeUsername(req.getUsername());
        validateUsername(username);
        if (userRepository.existsByUsername(username)) {
            throw conflict("登录名已存在");
        }
        User u = new User();
        u.setUsername(username);
        u.setNickname(blankToNull(req.getNickname()));
        validateNickname(u.getNickname());
        u.setAdmin(req.isAdmin());
        u.setCreatedAt(LocalDateTime.now());
        userRepository.save(u);
        return toDto(u);
    }

    @Transactional
    public UserItemDto update(Long id, UserUpdateRequest req, long currentUserId) {
        if (req == null) {
            throw badRequest("请求体不能为空");
        }
        User u = userRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在"));
        String username = normalizeUsername(req.getUsername());
        validateUsername(username);
        if (userRepository.existsByUsernameAndIdNot(username, id)) {
            throw conflict("登录名已存在");
        }
        validateNickname(blankToNull(req.getNickname()));

        boolean wasAdmin = u.isAdmin();
        boolean newAdmin = req.isAdmin();
        if (wasAdmin && !newAdmin && userRepository.countByAdminTrue() <= 1) {
            throw forbidden("不能取消唯一管理员的权限");
        }

        u.setUsername(username);
        u.setNickname(blankToNull(req.getNickname()));
        u.setAdmin(newAdmin);
        return toDto(u);
    }

    @Transactional
    public void delete(Long id, long currentUserId) {
        User u = userRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在"));
        if (u.getId() == currentUserId) {
            throw forbidden("不能删除当前登录账号");
        }
        if (u.isAdmin() && userRepository.countByAdminTrue() <= 1) {
            throw forbidden("不能删除唯一管理员");
        }
        userRepository.delete(u);
    }

    private static String normalizeUsername(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim();
    }

    private static void validateUsername(String username) {
        if (username.isEmpty()) {
            throw badRequest("登录名不能为空");
        }
        if (username.length() > USERNAME_MAX) {
            throw badRequest("登录名过长");
        }
    }

    private static void validateNickname(String nickname) {
        if (nickname != null && nickname.length() > NICKNAME_MAX) {
            throw badRequest("昵称过长");
        }
    }

    private static String blankToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private UserItemDto toDto(User u) {
        return new UserItemDto(
                u.getId(),
                u.getUsername(),
                u.getNickname(),
                u.isAdmin(),
                u.getCreatedAt());
    }

    private static ResponseStatusException badRequest(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }

    private static ResponseStatusException conflict(String msg) {
        return new ResponseStatusException(HttpStatus.CONFLICT, msg);
    }

    private static ResponseStatusException forbidden(String msg) {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, msg);
    }
}
