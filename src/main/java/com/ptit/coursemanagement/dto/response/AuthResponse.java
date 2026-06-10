package com.ptit.coursemanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

// Response khi đăng nhập thành công (FR-01)
@Data
@AllArgsConstructor
public class AuthResponse {
    private String accessToken;   // token ngắn hạn (15 phút)
    private String refreshToken;  // token dài hạn (7 ngày)
}