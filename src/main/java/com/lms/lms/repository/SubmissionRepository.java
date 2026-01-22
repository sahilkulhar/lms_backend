package com.lms.lms.repository;

import com.lms.lms.entity.Submission;
import com.lms.lms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignmentId(Long assignmentId);
    List<Submission> findByStudent(User student);
    Optional<Submission> findByAssignmentIdAndStudent(Long assignmentId, User student);
    Boolean existsByAssignmentIdAndStudent(Long assignmentId, User student);
}