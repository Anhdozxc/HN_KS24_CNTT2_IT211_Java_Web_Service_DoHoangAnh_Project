package com.ptit.coursemanagement.service;

import com.ptit.coursemanagement.dto.request.ChangePasswordRequest;
import com.ptit.coursemanagement.dto.request.RegisterRequest;
import com.ptit.coursemanagement.dto.response.AuthResponse;
import com.ptit.coursemanagement.dto.response.UserResponse;
import com.ptit.coursemanagement.entity.TokenBlacklist;
import com.ptit.coursemanagement.entity.User;
import com.ptit.coursemanagement.enums.Role;
import com.ptit.coursemanagement.exception.ResourceNotFoundException;
import com.ptit.coursemanagement.repository.TokenBlacklistRepository;
import com.ptit.coursemanagement.repository.UserRepository;
import com.ptit.coursemanagement.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistRepository tokenBlacklistRepository;

    // FR-01: Đăng nhập hệ thống (Cấp phát JWT)
    public AuthResponse login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Username hoặc mật khẩu không chính xác"));

        // Kiểm tra tài khoản có hoạt động không
        if (!user.getIsActive()) {
            throw new DisabledException("Tài khoản đã bị khóa");
        }

        // Kiểm tra mật khẩu
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("Username hoặc mật khẩu không chính xác");
        }

        // Tạo access token & refresh token
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        return new AuthResponse(accessToken, refreshToken);
    }

    // FR-02: Xoay vòng Token (Refresh Token)
    public AuthResponse refresh(String refreshToken) {
        // Kiểm tra refresh token hợp lệ
        if (!jwtUtil.isTokenValid(refreshToken)) {
            throw new RuntimeException("Refresh token không hợp lệ hoặc đã hết hạn");
        }

        // Kiểm tra refresh token có trong blacklist không
        if (tokenBlacklistRepository.existsByTokenString(refreshToken)) {
            throw new RuntimeException("Refresh token đã bị thu hồi");
        }

        String username = jwtUtil.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user"));

        // Tạo access token mới
        String newAccessToken = jwtUtil.generateAccessToken(user);
        return new AuthResponse(newAccessToken, refreshToken);
    }

    // FR-03: Đăng xuất (Revoke Token)
    public void logout(String token) {
        // Kiểm tra token hợp lệ
        if (!jwtUtil.isTokenValid(token)) {
            throw new RuntimeException("Token không hợp lệ");
        }

        // Thêm token vào blacklist
        TokenBlacklist blacklist = new TokenBlacklist();
        blacklist.setTokenString(token);
        blacklist.setRevokedAt(java.time.LocalDateTime.now());

        String username = jwtUtil.extractUsername(token);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user"));
        blacklist.setUser(user);

        tokenBlacklistRepository.save(blacklist);
    }

    // FR-10: Đổi mật khẩu
    public void changePassword(ChangePasswordRequest request) {
        // Lấy user hiện tại từ SecurityContext
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user"));

        // Kiểm tra mật khẩu cũ
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Mật khẩu cũ không chính xác");
        }

        // Cập nhật mật khẩu mới
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    // FR-04: Đăng ký tài khoản sinh viên mới
    public UserResponse register(RegisterRequest request) {
        // Kiểm tra trùng username (409 Conflict nếu trùng)
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username đã tồn tại");
        }
        // Kiểm tra trùng email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        // Mã hóa mật khẩu BCrypt strength 10 trước khi lưu DB
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole(Role.STUDENT); // đăng ký public thì luôn là STUDENT
        user.setIsActive(true);

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    // Chuyển Entity -> DTO (dùng lại ở nhiều chỗ)
    public UserResponse toDto(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setIsActive(user.getIsActive());
        return dto;
    }
}
