package com.ptit.coursemanagement.service;

import com.ptit.coursemanagement.dto.response.CourseResponse;
import com.ptit.coursemanagement.entity.Course;
import com.ptit.coursemanagement.entity.Enrollment;
import com.ptit.coursemanagement.entity.User;
import com.ptit.coursemanagement.exception.ResourceNotFoundException;
import com.ptit.coursemanagement.repository.CourseRepository;
import com.ptit.coursemanagement.repository.EnrollmentRepository;
import com.ptit.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// FR-06: Đăng ký tham gia khóa học – Student
@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    // Sinh viên đăng ký khóa học
    public void enrollCourse(Long courseId) {
        // Lấy user hiện tại (sinh viên)
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User student = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user"));

        // Lấy khóa học
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học ID: " + courseId));

        // Kiểm tra đã đăng ký chưa (409 Conflict)
        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), courseId)) {
            throw new RuntimeException("Bạn đã đăng ký khóa học này rồi");
        }

        // Tạo enrollment
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrolledAt(LocalDateTime.now());

        enrollmentRepository.save(enrollment);
    }

    // Lấy danh sách khóa học của sinh viên
    public List<Course> getStudentCourses() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User student = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user"));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.getId());
        return enrollments.stream().map(Enrollment::getCourse).toList();
    }

    // Hủy đăng ký khóa học
    public void unenrollCourse(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đăng ký ID: " + enrollmentId));

        enrollmentRepository.delete(enrollment);
    }

    // Lấy danh sách sinh viên của khóa học (admin/lecturer)
    public List<User> getEnrolledStudents(Long courseId) {
        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(courseId);
        return enrollments.stream().map(Enrollment::getStudent).toList();
    }
}
