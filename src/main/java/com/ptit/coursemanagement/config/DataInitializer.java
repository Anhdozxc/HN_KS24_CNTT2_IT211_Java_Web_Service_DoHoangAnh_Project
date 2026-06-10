package com.ptit.coursemanagement.config;

import com.ptit.coursemanagement.entity.Assignment;
import com.ptit.coursemanagement.entity.Course;
import com.ptit.coursemanagement.entity.User;
import com.ptit.coursemanagement.enums.Role;
import com.ptit.coursemanagement.repository.AssignmentRepository;
import com.ptit.coursemanagement.repository.CourseRepository;
import com.ptit.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "123456";

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        ensureUser(ADMIN_USERNAME, ADMIN_PASSWORD, "Administrator", "admin@ptit.edu.vn", Role.ADMIN);

        User lecturer = ensureUser("lecturer001", "123456", "Demo Lecturer", "lecturer001@ptit.edu.vn", Role.LECTURER);
        ensureUser("student001", "123456", "Demo Student", "student001@ptit.edu.vn", Role.STUDENT);

        Course course = courseRepository.findAll().stream()
                .filter(existing -> "IT211".equals(existing.getCourseCode()))
                .findFirst()
                .orElseGet(Course::new);
        course.setCourseCode("IT211");
        course.setCourseName("Java Web Service");
        course.setCredit(3);
        course.setLecturer(lecturer);
        Course savedCourse = courseRepository.save(course);

        boolean hasDemoAssignment = assignmentRepository.findByCourseId(savedCourse.getId()).stream()
                .anyMatch(assignment -> "Project Submission".equals(assignment.getTitle()));
        if (!hasDemoAssignment) {
            Assignment assignment = new Assignment();
            assignment.setCourse(savedCourse);
            assignment.setTitle("Project Submission");
            assignment.setDescription("Submit project repository or report URL.");
            assignment.setDueDate(LocalDateTime.now().plusDays(7));
            assignmentRepository.save(assignment);
        }
    }

    private User ensureUser(String username, String password, String fullName, String email, Role role) {
        User user = userRepository.findByUsername(username)
                .orElseGet(User::new);

        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRole(role);
        user.setIsActive(true);

        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(password, user.getPasswordHash())) {
            user.setPasswordHash(passwordEncoder.encode(password));
        }

        return userRepository.save(user);
    }
}