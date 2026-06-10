package com.ptit.coursemanagement.repository;

import com.ptit.coursemanagement.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // Kiểm tra sinh viên đã đăng ký khóa học chưa (tránh trùng)
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    // Lấy tất cả khóa học của 1 sinh viên
    List<Enrollment> findByStudentId(Long studentId);

    // Lấy tất cả sinh viên của 1 khóa học
    List<Enrollment> findByCourseId(Long courseId);
}