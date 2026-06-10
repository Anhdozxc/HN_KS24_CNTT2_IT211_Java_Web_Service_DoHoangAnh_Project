package com.ptit.coursemanagement.service;

import com.ptit.coursemanagement.dto.request.SubmissionRequest;
import com.ptit.coursemanagement.dto.response.SubmissionResponse;
import com.ptit.coursemanagement.entity.Assignment;
import com.ptit.coursemanagement.entity.Submission;
import com.ptit.coursemanagement.entity.User;
import com.ptit.coursemanagement.enums.SubmissionStatus;
import com.ptit.coursemanagement.exception.InvalidStateException;
import com.ptit.coursemanagement.exception.ResourceNotFoundException;
import com.ptit.coursemanagement.repository.AssignmentRepository;
import com.ptit.coursemanagement.repository.SubmissionRepository;
import com.ptit.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

// FR-07: Nộp bài tập / Đồ án (Gửi link GitHub hoặc File)
@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    // Sinh viên nộp bài
    public SubmissionResponse submitAssignment(SubmissionRequest request) {
        // Lấy user hiện tại
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User student = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user"));

        // Lấy bài tập
        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài tập ID: " + request.getAssignmentId()));

        // Kiểm tra đã nộp chưa (tránh nộp lặp lại)
        if (submissionRepository.existsByStudentIdAndAssignmentId(student.getId(), assignment.getId())) {
            throw new RuntimeException("Bạn đã nộp bài tập này rồi. Vui lòng cập nhật nếu cần");
        }

        // Tạo bài nộp
        Submission submission = new Submission();
        submission.setStudent(student);
        submission.setAssignment(assignment);
        submission.setReportUrl(request.getReportUrl());

        // Xác định trạng thái: nếu quá hạn thì LATE, không thì SUBMITTED
        if (LocalDateTime.now().isAfter(assignment.getDueDate())) {
            submission.setStatus(SubmissionStatus.LATE);
        } else {
            submission.setStatus(SubmissionStatus.SUBMITTED);
        }

        Submission saved = submissionRepository.save(submission);
        return toDto(saved);
    }

    // Lấy danh sách bài nộp của sinh viên
    public Page<SubmissionResponse> getStudentSubmissions(Pageable pageable) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User student = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user"));

        return submissionRepository.findByStudentId(student.getId(), pageable)
                .map(this::toDto);
    }

    // Lấy chi tiết bài nộp
    public SubmissionResponse getSubmission(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài nộp ID: " + submissionId));
        return toDto(submission);
    }

    // Cập nhật bài nộp (sinh viên chỉ cập nhật trước khi có feedback)
    public SubmissionResponse updateSubmission(Long submissionId, SubmissionRequest request) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài nộp ID: " + submissionId));

        // Chỉ cho phép cập nhật nếu chưa được chấm điểm
        if (submission.getStatus() == SubmissionStatus.GRADED) {
            throw new InvalidStateException("Không thể cập nhật bài đã được chấm điểm");
        }

        submission.setReportUrl(request.getReportUrl());
        Submission saved = submissionRepository.save(submission);
        return toDto(saved);
    }

    // Chuyển Entity -> DTO
    private SubmissionResponse toDto(Submission submission) {
        return SubmissionResponse.builder()
                .id(submission.getId())
                .studentId(submission.getStudent().getId())
                .studentName(submission.getStudent().getFullName())
                .assignmentId(submission.getAssignment().getId())
                .assignmentTitle(submission.getAssignment().getTitle())
                .reportUrl(submission.getReportUrl())
                .score(submission.getScore())
                .feedback(submission.getFeedback())
                .status(submission.getStatus())
                .submittedAt(submission.getSubmittedAt())
                .build();
    }
}
