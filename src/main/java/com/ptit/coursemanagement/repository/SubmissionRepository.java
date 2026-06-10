package com.ptit.coursemanagement.repository;

import com.ptit.coursemanagement.entity.Submission;
import com.ptit.coursemanagement.enums.SubmissionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    // Kiểm tra sinh viên đã nộp bài tập này chưa
    boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

    // Lấy bài nộp của sinh viên cho bài tập cụ thể
    Optional<Submission> findByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

    // Lấy tất cả bài nộp của 1 sinh viên (phân trang)
    Page<Submission> findByStudentId(Long studentId, Pageable pageable);

    // Lấy tất cả bài nộp cho 1 bài tập
    List<Submission> findByAssignmentId(Long assignmentId);

    // Tìm bài nộp theo trạng thái
    List<Submission> findByStatus(SubmissionStatus status);

    // Lấy bài nộp chưa chấm của 1 khóa học
    List<Submission> findByAssignmentCourseIdAndStatusNotAndScoreIsNull(Long courseId, SubmissionStatus status);
}
