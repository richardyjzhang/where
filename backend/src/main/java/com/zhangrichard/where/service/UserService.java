package com.zhangrichard.where.service;

import com.zhangrichard.where.dto.UserItemDto;
import com.zhangrichard.where.entity.User;
import com.zhangrichard.where.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<UserItemDto> listAllOrderByCreatedAtAsc() {
        return userRepository.findAllByOrderByCreatedAtAsc().stream()
                .map(this::toDto)
                .toList();
    }

    private UserItemDto toDto(User u) {
        return new UserItemDto(
                u.getId(),
                u.getUsername(),
                u.getNickname(),
                u.isAdmin(),
                u.getCreatedAt());
    }
}
