package com.ptit.coursemanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

// Chuẩn response theo SRS: { success, message, data }
@Data
@AllArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}