package com.ptit.coursemanagement.dto.response;

import com.ptit.coursemanagement.enums.Role;
import lombok.Data;

// DTO trả về thông tin user (không lộ passwordHash)
@Data
public class UserResponse {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private Role role;
    private Boolean isActive;
}