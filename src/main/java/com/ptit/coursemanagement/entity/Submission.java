package com.ptit.coursemanagement.entity;

import com.ptit.coursemanagement.enums.SubmissionStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
@Data
@NoArgsConstructor
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Sinh viên nộp bài
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    // Bài tập/đồ án của sinh viên này
    @ManyToOne
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    // Link repository GitHub hoặc URL file nộp
    @Column(nullable = false)
    private String reportUrl;

    // Điểm số (0-100), nếu chưa chấm thì null
    @Column
    private Double score;

    // Phản hồi của giáo viên
    @Column(columnDefinition = "TEXT")
    private String feedback;

    // Trạng thái nộp: PENDING, SUBMITTED, LATE, GRADED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubmissionStatus status;

    // Ngày nộp
    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
        if (status == null) {
            status = SubmissionStatus.SUBMITTED;
        }
    }
}
