package com.zhangrichard.where.service;

import cn.dev33.satoken.stp.StpUtil;
import com.zhangrichard.where.dto.LoginResponse;
import com.zhangrichard.where.entity.User;
import com.zhangrichard.where.repository.UserRepository;
import com.zhangrichard.where.util.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String SESSION_USERNAME = "username";
    private static final ZoneId SERVER_ZONE = ZoneId.of("Asia/Shanghai");

    private final UserRepository userRepository;

    /**
     * 动态明文口令：username + 两位(月-1) + 两位(日-1)，例如 4月10日 → username0309。
     * 与前端约定：传输 SHA-256(username + 明文)。
     */
    static String expectedPlainPassword(String username, LocalDate today) {
        int mm = today.getMonthValue() - 1;
        int dd = today.getDayOfMonth() - 1;
        return String.format("%s%02d%02d", username, mm, dd);
    }

    public LoginResponse login(String username, String passwordHash) {
        if (username == null || username.isBlank()) {
            throw unauthorized();
        }
        username = username.trim();
        if (passwordHash == null || passwordHash.isBlank()) {
            throw unauthorized();
        }
        passwordHash = passwordHash.trim().toLowerCase();

        Optional<User> opt = userRepository.findByUsername(username);
        if (opt.isEmpty()) {
            throw unauthorized();
        }
        User user = opt.get();

        LocalDate today = LocalDate.now(SERVER_ZONE);
        String expectedPlain = expectedPlainPassword(username, today);
        String expectedHash = PasswordHasher.sha256HexUtf8(username + expectedPlain);
        if (!PasswordHasher.hexEqualsConstantTime(passwordHash, expectedHash)) {
            throw unauthorized();
        }

        StpUtil.login(user.getId());
        StpUtil.getSession().set(SESSION_USERNAME, user.getUsername());

        String nickname = user.getNickname() != null ? user.getNickname() : "";
        return new LoginResponse(StpUtil.getTokenValue(), user.getUsername(), nickname, user.isAdmin());
    }

    public void logout() {
        StpUtil.logout();
    }

    public Map<String, Object> currentUser() {
        if (!StpUtil.isLogin()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        long uid = StpUtil.getLoginIdAsLong();
        User u = userRepository
                .findById(uid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        String nickname = u.getNickname() != null ? u.getNickname() : "";
        return Map.of("username", u.getUsername(), "nickname", nickname, "admin", u.isAdmin());
    }

    private static ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
    }
}
