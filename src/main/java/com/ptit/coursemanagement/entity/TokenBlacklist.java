package com.ptit.coursemanagement.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

// Bảng đen: token bị thu hồi sau khi logout (FR-03)
@Entity
@Table(name = "token_blacklist")
@Data
public class TokenBlacklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Chuỗi JWT bị thu hồi
    @Column(columnDefinition = "TEXT", nullable = false)
    private String tokenString;

    private LocalDateTime revokedAt = LocalDateTime.now();

    // Token của user nào
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}