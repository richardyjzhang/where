package com.zhangrichard.where.config;

import com.zhangrichard.where.entity.User;
import com.zhangrichard.where.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 仅当 user 表为空时插入默认 admin 用户（口令为按日动态，见 AuthService）
 */
@Component
@RequiredArgsConstructor
public class UserDataInitializer implements CommandLineRunner {

    private static final String SEED_USERNAME = "admin";

    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        User u = new User();
        u.setUsername(SEED_USERNAME);
        u.setNickname("管理员");
        u.setAdmin(true);
        u.setCreatedAt(LocalDateTime.now());
        userRepository.save(u);
    }
}
