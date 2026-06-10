package com.ptit.coursemanagement.controller.admin;

import com.ptit.coursemanagement.dto.request.CourseRequest;
import com.ptit.coursemanagement.dto.response.ApiResponse;
import com.ptit.coursemanagement.dto.response.CourseResponse;
import com.ptit.coursemanagement.service.CourseService;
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
@RequestMapping("/api/v1/admin/courses")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCourseController {

    private final CourseService courseService;

    /**
     * Tạo khóa học mới
     * POST /api/v1/admin/courses
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(@Valid @RequestBody CourseRequest request) {
        CourseResponse response = courseService.createCourse(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo khóa học thành công", response));
    }

    /**
     * Lấy danh sách khóa học (phân trang + tìm kiếm)
     * GET /api/v1/admin/courses?keyword=java
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<CourseResponse>>> getCourses(
            @RequestParam(required = false) String keyword,
            Pageable pageable) {
        Page<CourseResponse> response = courseService.getCourses(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách khóa học thành công", response));
    }

    /**
     * Lấy chi tiết khóa học
     * GET /api/v1/admin/courses/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable Long id) {
        CourseResponse response = courseService.getCourseById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết khóa học thành công", response));
    }

    /**
     * Cập nhật khóa học
     * PUT /api/v1/admin/courses/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequest request) {
        CourseResponse response = courseService.updateCourse(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật khóa học thành công", response));
    }

    /**
     * Xóa khóa học
     * DELETE /api/v1/admin/courses/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa khóa học thành công", null));
    }
}
