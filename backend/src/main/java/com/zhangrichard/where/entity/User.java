package com.zhangrichard.where.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "`user`")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    /** 展示用昵称 */
    @Column(length = 128)
    private String nickname;

    /** 是否为管理员 */
    @Column(name = "is_admin", nullable = false)
    private boolean admin;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
