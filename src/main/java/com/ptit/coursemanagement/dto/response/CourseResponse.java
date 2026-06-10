package com.ptit.coursemanagement.dto.response;

import lombok.Data;

@Data
public class CourseResponse {
    private Long id;
    private String courseCode;
    private String courseName;
    private Integer credit;
    private String lecturerName; // tên giảng viên phụ trách
}