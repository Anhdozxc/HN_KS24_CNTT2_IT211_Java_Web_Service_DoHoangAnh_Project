package com.ptit.coursemanagement.repository;

import com.ptit.coursemanagement.entity.TokenBlacklist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenBlacklistRepository extends JpaRepository<TokenBlacklist, Long> {

    // Kiểm tra token có trong blacklist không (dùng trong JwtAuthFilter)
    boolean existsByTokenString(String tokenString);
}