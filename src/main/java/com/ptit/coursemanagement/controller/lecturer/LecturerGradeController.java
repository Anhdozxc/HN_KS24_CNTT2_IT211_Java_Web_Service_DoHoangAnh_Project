package com.ptit.coursemanagement.controller.lecturer;

import com.ptit.coursemanagement.dto.request.GradeRequest;
import com.ptit.coursemanagement.dto.response.ApiResponse;
import com.ptit.coursemanagement.dto.response.SubmissionResponse;
import com.ptit.coursemanagement.service.GradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * FR-08: Chấm điểm & Ghi chú nhận xét (Feedback)
 * Chỉ LECTURER truy cập được
 */
@RestController
@RequestMapping("/api/v1/lecturer/grades")
@RequiredArgsConstructor
@PreAuthorize("hasRole('LECTURER')")
public class LecturerGradeController {

    private final GradeService gradeService;

    /**
     * Chấm điểm bài nộp
     * PUT /api/v1/lecturer/grades/{submissionId}
     */
    @PutMapping("/{submissionId}")
    public ResponseEntity<ApiResponse<SubmissionResponse>> gradeSubmission(
            @PathVariable Long submissionId,
            @Valid @RequestBody GradeRequest request) {
        SubmissionResponse response = gradeService.gradeSubmission(submissionId, request);
        return ResponseEntity.ok(ApiResponse.success("Chấm điểm thành công", response));
    }

    /**
     * Lấy chi tiết bài nộp để chấm
     * GET /api/v1/lecturer/grades/{submissionId}
     */
    @GetMapping("/{submissionId}")
    public ResponseEntity<ApiResponse<SubmissionResponse>> getSubmissionForGrading(@PathVariable Long submissionId) {
        SubmissionResponse response = gradeService.getSubmission(submissionId);
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết bài nộp thành công", response));
    }
}
