package com.ptit.coursemanagement.controller.lecturer;

import com.ptit.coursemanagement.dto.response.ApiResponse;
import com.ptit.coursemanagement.dto.response.MaterialResponse;
import com.ptit.coursemanagement.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * FR-09: Tải lên Tài liệu bài giảng (Lecture Materials)
 * Chỉ LECTURER truy cập được
 */
@RestController
@RequestMapping("/api/v1/lecturer/materials")
@RequiredArgsConstructor
@PreAuthorize("hasRole('LECTURER')")
public class LecturerMaterialController {

    private final MaterialService materialService;

    /**
     * Upload tài liệu bài giảng
     * POST /api/v1/lecturer/materials
     * Body: form-data với course_id, title, description, file
     */
    @PostMapping
    public ResponseEntity<ApiResponse<MaterialResponse>> uploadMaterial(
            @RequestParam Long courseId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam String fileUrl, // URL tệp đã upload lên cloud
            @RequestParam(required = false) String fileType,
            @RequestParam(required = false) Long fileSize) {

        MaterialResponse response = materialService.uploadMaterial(
                courseId, title, description, fileUrl, fileType, fileSize);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Upload tài liệu thành công", response));
    }

    /**
     * Lấy danh sách tài liệu của khóa học
     * GET /api/v1/lecturer/materials?courseId=1
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<MaterialResponse>>> getCourseMaterials(
            @RequestParam Long courseId,
            Pageable pageable) {
        Page<MaterialResponse> response = materialService.getCourseMaterials(courseId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách tài liệu thành công", response));
    }

    /**
     * Lấy chi tiết tài liệu
     * GET /api/v1/lecturer/materials/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MaterialResponse>> getMaterial(@PathVariable Long id) {
        MaterialResponse response = materialService.getMaterial(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết tài liệu thành công", response));
    }

    /**
     * Xóa tài liệu
     * DELETE /api/v1/lecturer/materials/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMaterial(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa tài liệu thành công", null));
    }
}
