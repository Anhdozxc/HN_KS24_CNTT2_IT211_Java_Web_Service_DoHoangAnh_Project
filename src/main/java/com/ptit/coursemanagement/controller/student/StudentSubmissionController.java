package com.ptit.coursemanagement.controller.student;

import com.ptit.coursemanagement.dto.request.SubmissionRequest;
import com.ptit.coursemanagement.dto.response.ApiResponse;
import com.ptit.coursemanagement.dto.response.SubmissionResponse;
import com.ptit.coursemanagement.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * FR-07: Nộp bài tập / Đồ án (Gửi link GitHub hoặc File)
 * Chỉ STUDENT truy cập được
 */
@RestController
@RequestMapping("/api/v1/student/submissions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentSubmissionController {

    private final SubmissionService submissionService;

    /**
     * Nộp bài tập
     * POST /api/v1/student/submissions
     */
    @PostMapping
    public ResponseEntity<ApiResponse<SubmissionResponse>> submitAssignment(@Valid @RequestBody SubmissionRequest request) {
        SubmissionResponse response = submissionService.submitAssignment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Nộp bài thành công", response));
    }

    /**
     * Lấy danh sách bài nộp của sinh viên
     * GET /api/v1/student/submissions
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<SubmissionResponse>>> getMySubmissions(Pageable pageable) {
        Page<SubmissionResponse> response = submissionService.getStudentSubmissions(pageable);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bài nộp thành công", response));
    }

    /**
     * Lấy chi tiết bài nộp
     * GET /api/v1/student/submissions/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SubmissionResponse>> getSubmission(@PathVariable Long id) {
        SubmissionResponse response = submissionService.getSubmission(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết bài nộp thành công", response));
    }

    /**
     * Cập nhật bài nộp (chỉ nếu chưa được chấm)
     * PUT /api/v1/student/submissions/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SubmissionResponse>> updateSubmission(
            @PathVariable Long id,
            @Valid @RequestBody SubmissionRequest request) {
        SubmissionResponse response = submissionService.updateSubmission(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật bài nộp thành công", response));
    }
}
