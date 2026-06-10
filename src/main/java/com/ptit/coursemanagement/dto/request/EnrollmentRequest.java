package com.ptit.coursemanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

// FR-06: Student đăng ký khóa học
@Data
public class EnrollmentRequest {

    @NotNull(message = "ID khóa học không được để trống")
    private Long courseId;
}