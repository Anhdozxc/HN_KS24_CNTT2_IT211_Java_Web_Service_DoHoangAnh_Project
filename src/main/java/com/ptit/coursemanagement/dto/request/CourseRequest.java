package com.ptit.coursemanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// FR-05: Admin tạo/cập nhật khóa học
@Data
public class CourseRequest {

    @NotBlank(message = "Mã khóa học không được để trống")
    private String courseCode;

    @NotBlank(message = "Tên khóa học không được để trống")
    private String courseName;

    @NotNull(message = "Số tín chỉ không được để trống")
    private Integer credit;

    private Long lecturerId; // ID giảng viên phụ trách (tùy chọn)
}