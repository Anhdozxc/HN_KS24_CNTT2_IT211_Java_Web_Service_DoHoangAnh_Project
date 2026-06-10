package com.ptit.coursemanagement.service;

import com.ptit.coursemanagement.dto.response.MaterialResponse;
import com.ptit.coursemanagement.entity.Course;
import com.ptit.coursemanagement.entity.Material;
import com.ptit.coursemanagement.entity.User;
import com.ptit.coursemanagement.exception.ResourceNotFoundException;
import com.ptit.coursemanagement.repository.CourseRepository;
import com.ptit.coursemanagement.repository.MaterialRepository;
import com.ptit.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

// FR-09: Tải lên Tài liệu bài giảng (Lecture Materials)
@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    // Upload tài liệu bài giảng
    public MaterialResponse uploadMaterial(Long courseId, String title, String description,
                                          String fileUrl, String fileType, Long fileSize) {
        // Lấy user hiện tại (giáo viên)
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User lecturer = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user"));

        // Lấy khóa học
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học ID: " + courseId));

        // Tạo tài liệu
        Material material = new Material();
        material.setCourse(course);
        material.setLecturer(lecturer);
        material.setTitle(title);
        material.setDescription(description);
        material.setFileUrl(fileUrl);
        material.setFileType(fileType);
        material.setFileSize(fileSize);

        Material saved = materialRepository.save(material);
        return toDto(saved);
    }

    // Lấy danh sách tài liệu của khóa học (phân trang)
    public Page<MaterialResponse> getCourseMaterials(Long courseId, Pageable pageable) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học ID: " + courseId));

        return materialRepository.findByCourseId(courseId, pageable)
                .map(this::toDto);
    }

    // Lấy chi tiết tài liệu
    public MaterialResponse getMaterial(Long materialId) {
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài liệu ID: " + materialId));
        return toDto(material);
    }

    // Xóa tài liệu
    public void deleteMaterial(Long materialId) {
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài liệu ID: " + materialId));
        materialRepository.delete(material);
    }

    // Chuyển Entity -> DTO
    private MaterialResponse toDto(Material material) {
        return MaterialResponse.builder()
                .id(material.getId())
                .courseId(material.getCourse().getId())
                .courseName(material.getCourse().getCourseName())
                .lecturerId(material.getLecturer().getId())
                .lecturerName(material.getLecturer().getFullName())
                .title(material.getTitle())
                .description(material.getDescription())
                .fileUrl(material.getFileUrl())
                .fileType(material.getFileType())
                .fileSize(material.getFileSize())
                .createdAt(material.getCreatedAt())
                .build();
    }
}
