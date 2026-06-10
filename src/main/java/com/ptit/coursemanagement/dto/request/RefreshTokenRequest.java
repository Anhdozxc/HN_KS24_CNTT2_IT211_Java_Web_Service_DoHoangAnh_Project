package com.ptit.coursemanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// FR-02: Gửi refresh token để lấy access token mới
@Data
public class RefreshTokenRequest {

    @NotBlank(message = "Refresh token không được để trống")
    private String refreshToken;
}