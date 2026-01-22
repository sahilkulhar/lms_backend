package com.lms.lms.repository;

import com.lms.lms.entity.Course;
import com.lms.lms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Page<Course> findByInstructor(User instructor, Pageable pageable);
    List<Course> findByInstructor(User instructor); // Keep for backward compatibility

    Page<Course> findByActiveTrue(Pageable pageable);
    List<Course> findByActiveTrue(); // Keep for backward compatibility

    Optional<Course> findByCourseCode(String courseCode);
    Boolean existsByCourseCode(String courseCode);
}