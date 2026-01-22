package com.lms.lms.repository;

import com.lms.lms.entity.Enrollment;
import com.lms.lms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Page<Enrollment> findByStudent(User student, Pageable pageable);
    List<Enrollment> findByStudent(User student);

    Page<Enrollment> findByCourseId(Long courseId, Pageable pageable);
    List<Enrollment> findByCourseId(Long courseId);

    Optional<Enrollment> findByStudentAndCourseId(User student, Long courseId);
    Boolean existsByStudentAndCourseId(User student, Long courseId);
}