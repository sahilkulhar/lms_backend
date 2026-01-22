package com.lms.lms.repository;

import com.lms.lms.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByModuleId(Long moduleId);
    List<Assignment> findByModuleCourseId(Long courseId);
}