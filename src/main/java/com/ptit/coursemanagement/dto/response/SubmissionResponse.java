package com.ptit.coursemanagement.dto.response;

import com.ptit.coursemanagement.enums.SubmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubmissionResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long assignmentId;
    private String assignmentTitle;
    private String reportUrl;
    private Double score;
    private String feedback;
    private SubmissionStatus status;
    private LocalDateTime submittedAt;
}
