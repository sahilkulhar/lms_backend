package com.lms.lms.service;

import com.lms.lms.dto.EnrollmentRequest;
import com.lms.lms.dto.PageResponse;
import com.lms.lms.entity.Course;
import com.lms.lms.entity.Enrollment;
import com.lms.lms.entity.User;
import com.lms.lms.exception.ResourceNotFoundException;
import com.lms.lms.repository.CourseRepository;
import com.lms.lms.repository.EnrollmentRepository;
import com.lms.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public Enrollment enrollStudent(EnrollmentRequest request) {
        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (enrollmentRepository.existsByStudentAndCourseId(student, request.getCourseId())) {
            throw new RuntimeException("Student already enrolled in this course");
        }

        if (course.getCapacity() != null && course.getEnrollments().size() >= course.getCapacity()) {
            throw new RuntimeException("Course capacity reached");
        }

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .status(Enrollment.EnrollmentStatus.ACTIVE)
                .progress(0.0)
                .build();

        return enrollmentRepository.save(enrollment);
    }

    // NEW: Paginated
    public PageResponse<Enrollment> getStudentEnrollments(Long studentId, Pageable pageable) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Page<Enrollment> enrollmentPage = enrollmentRepository.findByStudent(student, pageable);
        return mapToPageResponse(enrollmentPage);
    }

    @Deprecated
    public List<Enrollment> getStudentEnrollments(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return enrollmentRepository.findByStudent(student);
    }

    // NEW: Paginated
    public PageResponse<Enrollment> getCourseEnrollments(Long courseId, Pageable pageable) {
        Page<Enrollment> enrollmentPage = enrollmentRepository.findByCourseId(courseId, pageable);
        return mapToPageResponse(enrollmentPage);
    }

    @Deprecated
    public List<Enrollment> getCourseEnrollments(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }

    @Transactional
    public Enrollment updateEnrollmentProgress(Long enrollmentId, Double progress) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        enrollment.setProgress(progress);

        if (progress >= 100.0) {
            enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());
        }

        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public Enrollment dropEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        enrollment.setStatus(Enrollment.EnrollmentStatus.DROPPED);
        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void deleteEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        enrollmentRepository.delete(enrollment);
    }

    private PageResponse<Enrollment> mapToPageResponse(Page<Enrollment> enrollmentPage) {
        return PageResponse.<Enrollment>builder()
                .content(enrollmentPage.getContent())
                .pageNumber(enrollmentPage.getNumber())
                .pageSize(enrollmentPage.getSize())
                .totalElements(enrollmentPage.getTotalElements())
                .totalPages(enrollmentPage.getTotalPages())
                .last(enrollmentPage.isLast())
                .first(enrollmentPage.isFirst())
                .build();
    }
}