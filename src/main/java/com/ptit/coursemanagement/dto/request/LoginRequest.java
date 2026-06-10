package com.ptit.coursemanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// FR-01: Dữ liệu đăng nhập
@Data
public class LoginRequest {

    @NotBlank(message = "Username không được để trống")
    private String username;

    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;
}