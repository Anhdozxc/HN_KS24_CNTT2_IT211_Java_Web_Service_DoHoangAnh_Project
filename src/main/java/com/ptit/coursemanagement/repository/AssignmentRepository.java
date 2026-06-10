package com.ptit.coursemanagement.repository;

import com.ptit.coursemanagement.entity.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    // Lấy tất cả bài tập của 1 khóa học
    List<Assignment> findByCourseId(Long courseId);

    // Lấy bài tập của khóa học (phân trang)
    Page<Assignment> findByCourseId(Long courseId, Pageable pageable);

    // Tìm kiếm bài tập theo tiêu đề
    Page<Assignment> findByTitleContainingIgnoreCaseAndCourseId(String title, Long courseId, Pageable pageable);
}
