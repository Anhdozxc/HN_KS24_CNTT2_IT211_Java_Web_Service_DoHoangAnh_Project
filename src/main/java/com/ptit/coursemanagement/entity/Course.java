package com.ptit.coursemanagement.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "courses")
@Data
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String courseCode;

    @Column(nullable = false)
    private String courseName;

    private Integer credit;

    // Giảng viên phụ trách khóa học
    @ManyToOne
    @JoinColumn(name = "lecturer_id")
    private User lecturer;
}