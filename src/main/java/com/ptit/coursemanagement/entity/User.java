package com.ptit.coursemanagement.entity;

import com.ptit.coursemanagement.enums.Role;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tên đăng nhập, không trùng
    @Column(nullable = false, unique = true)
    private String username;

    // Mật khẩu đã mã hóa BCrypt (không bao giờ lưu plain text)
    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // true = tài khoản đang hoạt động, false = bị khóa
    @Column(nullable = false)
    private Boolean isActive = true;

    private String fullName;

    @Column(unique = true)
    private String email;
}