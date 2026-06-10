package com.ptit.coursemanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// FR-07: Nộp bài tập / Đồ án
@Data
public class SubmissionRequest {

    @NotNull(message = "ID bài tập không được để trống")
    private Long assignmentId;

    // Repository link GitHub hoặc URL file nộp
    @NotBlank(message = "URL nộp bài không được để trống")
    private String reportUrl;
}
