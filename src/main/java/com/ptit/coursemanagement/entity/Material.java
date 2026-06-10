package com.ptit.coursemanagement.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "materials")
@Data
@NoArgsConstructor
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Khóa học chứa tài liệu này
    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    // Giáo viên upload
    @ManyToOne
    @JoinColumn(name = "lecturer_id", nullable = false)
    private User lecturer;

    // Tiêu đề tài liệu
    @Column(nullable = false)
    private String title;

    // Mô tả
    @Column(columnDefinition = "TEXT")
    private String description;

    // URL tài liệu trên cloud hoặc local
    @Column(nullable = false)
    private String fileUrl;

    // Loại file (PDF, DOCX, PPT...)
    @Column
    private String fileType;

    // Dung lượng file (bytes)
    @Column
    private Long fileSize;

    // Ngày upload
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
