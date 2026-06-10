package com.ptit.coursemanagement.service;

import com.ptit.coursemanagement.dto.request.GradeRequest;
import com.ptit.coursemanagement.dto.response.SubmissionResponse;
import com.ptit.coursemanagement.entity.Submission;
import com.ptit.coursemanagement.enums.SubmissionStatus;
import com.ptit.coursemanagement.exception.InvalidStateException;
import com.ptit.coursemanagement.exception.ResourceNotFoundException;
import com.ptit.coursemanagement.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// FR-08: Chấm điểm & Ghi chú nhận xét (Feedback)
@Service
@RequiredArgsConstructor
public class GradeService {

    private final SubmissionRepository submissionRepository;

    // Chấm điểm bài nộp
    public SubmissionResponse gradeSubmission(Long submissionId, GradeRequest request) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài nộp ID: " + submissionId));

        // Kiểm tra trạng thái: phải là SUBMITTED hoặc LATE mới được chấm
        if (submission.getStatus() != SubmissionStatus.SUBMITTED &&
            submission.getStatus() != SubmissionStatus.LATE) {
            throw new InvalidStateException("Chỉ có thể chấm điểm bài nộp ở trạng thái SUBMITTED hoặc LATE");
        }

        // Cập nhật điểm & feedback
        submission.setScore(request.getScore());
        submission.setFeedback(request.getFeedback());
        submission.setStatus(SubmissionStatus.GRADED);

        Submission saved = submissionRepository.save(submission);
        return toDto(saved);
    }

    // Lấy chi tiết bài nộp
    public SubmissionResponse getSubmission(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài nộp ID: " + submissionId));
        return toDto(submission);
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
