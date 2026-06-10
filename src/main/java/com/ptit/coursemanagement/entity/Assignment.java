package com.ptit.coursemanagement.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "assignments")
@Data
@NoArgsConstructor
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Liên kết đến khóa học
    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    // Tiêu đề bài tập
    @Column(nullable = false)
    private String title;

    // Mô tả chi tiết
    @Column(columnDefinition = "TEXT")
    private String description;

    // Ngày hạn chót nộp
    @Column(nullable = false)
    private LocalDateTime dueDate;

    // Ngày tạo
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
