package com.ptit.coursemanagement.service;

import com.ptit.coursemanagement.dto.request.UserCreateRequest;
import com.ptit.coursemanagement.dto.request.UserUpdateRequest;
import com.ptit.coursemanagement.dto.response.UserResponse;
import com.ptit.coursemanagement.entity.User;
import com.ptit.coursemanagement.exception.ResourceNotFoundException;
import com.ptit.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Tạo user mới (admin tạo lecturer, student...)
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username đã tồn tại");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        user.setIsActive(true);

        return toDto(userRepository.save(user));
    }

    // Lấy danh sách user có phân trang + tìm kiếm theo keyword
    public Page<UserResponse> getUsers(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.isBlank()) {
            // Dùng Stream API để map Entity -> DTO (theo yêu cầu SRS)
            return userRepository
                    .findByFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(keyword, keyword, pageable)
                    .map(this::toDto);
        }
        return userRepository.findAll(pageable).map(this::toDto);
    }

    // Lấy 1 user theo ID
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user ID: " + id));
        return toDto(user);
    }

    // Cập nhật thông tin user
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user ID: " + id));

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        // Chỉ cập nhật password nếu có gửi lên
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        return toDto(userRepository.save(user));
    }

    // Xóa mềm: isActive = false (không xóa hẳn khỏi DB)
    public void deactivateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user ID: " + id));
        user.setIsActive(false);
        userRepository.save(user);
    }

    // Map Entity -> DTO (dùng Stream API khi xử lý collection)
    private UserResponse toDto(User user) {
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
