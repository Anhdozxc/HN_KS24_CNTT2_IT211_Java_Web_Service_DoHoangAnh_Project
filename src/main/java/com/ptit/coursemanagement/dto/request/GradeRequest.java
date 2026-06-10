package com.ptit.coursemanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

// FR-08: Chấm điểm & Ghi chú nhận xét
@Data
public class GradeRequest {

    @NotNull(message = "Điểm số không được để trống")
    @Min(value = 0, message = "Điểm số tối thiểu là 0")
    @Max(value = 100, message = "Điểm số tối đa là 100")
    private Double score;

    private String feedback; // Ghi chú phản hồi
}
