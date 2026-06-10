package com.ptit.coursemanagement.controller.admin;

import com.ptit.coursemanagement.dto.request.UserCreateRequest;
import com.ptit.coursemanagement.dto.request.UserUpdateRequest;
import com.ptit.coursemanagement.dto.response.ApiResponse;
import com.ptit.coursemanagement.dto.response.UserResponse;
import com.ptit.coursemanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * FR-05: Quản lý Người dùng & Lớp học (CRUD, Tìm kiếm, Phân trang)
 * Chỉ ADMIN truy cập được
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    /**
     * Tạo user mới
     * POST /api/v1/admin/users
     */
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo user thành công", response));
    }

    /**
     * Lấy danh sách users (phân trang + tìm kiếm)
     * GET /api/v1/admin/users?keyword=abc
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsers(
            @RequestParam(required = false) String keyword,
            Pageable pageable) {
        Page<UserResponse> response = userService.getUsers(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách user thành công", response));
    }

    /**
     * Lấy chi tiết user
     * GET /api/v1/admin/users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết user thành công", response));
    }

    /**
     * Cập nhật user
     * PUT /api/v1/admin/users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        UserResponse response = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật user thành công", response));
    }

    /**
     * Xóa mềm user (deactivate)
     * DELETE /api/v1/admin/users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa user thành công", null));
    }
}