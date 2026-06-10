package com.ptit.coursemanagement.controller.student;

import com.ptit.coursemanagement.dto.response.ApiResponse;
import com.ptit.coursemanagement.dto.response.CourseResponse;
import com.ptit.coursemanagement.entity.Course;
import com.ptit.coursemanagement.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * FR-06: Đăng ký tham gia khóa học – Student
 * Chỉ STUDENT truy cập được
 */
@RestController
@RequestMapping("/api/v1/student/enrollments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentEnrollmentController {

    private final EnrollmentService enrollmentService;

    /**
     * Sinh viên đăng ký khóa học
     * POST /api/v1/student/enrollments
     * Body: { "courseId": 1 }
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> enrollCourse(@RequestParam Long courseId) {
        enrollmentService.enrollCourse(courseId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đăng ký khóa học thành công", null));
    }

    /**
     * Lấy danh sách khóa học của sinh viên
     * GET /api/v1/student/enrollments
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getMyCourses() {
        List<Course> courses = enrollmentService.getStudentCourses();
        List<CourseResponse> response = courses.stream().map(course -> {
            CourseResponse dto = new CourseResponse();
            dto.setId(course.getId());
            dto.setCourseCode(course.getCourseCode());
            dto.setCourseName(course.getCourseName());
            dto.setCredit(course.getCredit());
            dto.setLecturerName(course.getLecturer().getFullName());
            return dto;
        }).toList();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách khóa học thành công", response));
    }

    /**
     * Hủy đăng ký khóa học
     * DELETE /api/v1/student/enrollments/{enrollmentId}
     */
    @DeleteMapping("/{enrollmentId}")
    public ResponseEntity<ApiResponse<Void>> unenrollCourse(@PathVariable Long enrollmentId) {
        enrollmentService.unenrollCourse(enrollmentId);
        return ResponseEntity.ok(ApiResponse.success("Hủy đăng ký khóa học thành công", null));
    }
}
