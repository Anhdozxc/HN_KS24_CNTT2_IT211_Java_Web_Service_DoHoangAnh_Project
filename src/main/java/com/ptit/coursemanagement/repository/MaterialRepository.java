package com.ptit.coursemanagement.repository;

import com.ptit.coursemanagement.entity.Material;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    // Lấy tất cả tài liệu của 1 khóa học (phân trang)
    Page<Material> findByCourseId(Long courseId, Pageable pageable);

    // Lấy tài liệu của khóa học (không phân trang)
    List<Material> findByCourseId(Long courseId);

    // Lấy tài liệu của 1 giáo viên
    List<Material> findByLecturerId(Long lecturerId);

    // Tìm kiếm tài liệu theo tiêu đề
    Page<Material> findByTitleContainingIgnoreCaseAndCourseId(String title, Long courseId, Pageable pageable);
}
