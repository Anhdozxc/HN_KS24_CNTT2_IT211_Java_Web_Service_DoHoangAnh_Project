package com.ptit.coursemanagement.service;

import com.ptit.coursemanagement.dto.request.CourseRequest;
import com.ptit.coursemanagement.dto.response.CourseResponse;
import com.ptit.coursemanagement.entity.Course;
import com.ptit.coursemanagement.entity.User;
import com.ptit.coursemanagement.exception.ResourceNotFoundException;
import com.ptit.coursemanagement.repository.CourseRepository;
import com.ptit.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

// Quản lý khóa học (CRUD)
@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    // Tạo khóa học mới
    public CourseResponse createCourse(CourseRequest request) {
        // Kiểm tra trùng mã khóa học
        if (courseRepository.existsByCourseCode(request.getCourseCode())) {
            throw new RuntimeException("Mã khóa học đã tồn tại");
        }

        // Lấy giáo viên phụ trách
        User lecturer = userRepository.findById(request.getLecturerId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giáo viên ID: " + request.getLecturerId()));

        Course course = new Course();
        course.setCourseCode(request.getCourseCode());
        course.setCourseName(request.getCourseName());
        course.setCredit(request.getCredit());
        course.setLecturer(lecturer);

        return toDto(courseRepository.save(course));
    }

    // Lấy danh sách khóa học (phân trang + tìm kiếm)
    public Page<CourseResponse> getCourses(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.isBlank()) {
            return courseRepository
                    .findByCourseNameContainingIgnoreCaseOrCourseCodeContainingIgnoreCase(keyword, keyword, pageable)
                    .map(this::toDto);
        }
        return courseRepository.findAll(pageable).map(this::toDto);
    }

    // Lấy chi tiết khóa học
    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học ID: " + id));
        return toDto(course);
    }

    // Cập nhật khóa học
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học ID: " + id));

        course.setCourseName(request.getCourseName());
        course.setCredit(request.getCredit());

        if (request.getLecturerId() != null) {
            User lecturer = userRepository.findById(request.getLecturerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giáo viên"));
            course.setLecturer(lecturer);
        }

        return toDto(courseRepository.save(course));
    }

    // Xóa khóa học
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học ID: " + id));
        courseRepository.delete(course);
    }

    // Chuyển Entity -> DTO
    private CourseResponse toDto(Course course) {
        CourseResponse response = new CourseResponse();
        response.setId(course.getId());
        response.setCourseCode(course.getCourseCode());
        response.setCourseName(course.getCourseName());
        response.setCredit(course.getCredit());
        response.setLecturerName(course.getLecturer().getFullName());
        return response;
    }
}
