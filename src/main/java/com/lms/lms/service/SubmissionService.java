package com.lms.lms.service;

import com.lms.lms.dto.SubmissionRequest;
import com.lms.lms.entity.Assignment;
import com.lms.lms.entity.Submission;
import com.lms.lms.entity.User;
import com.lms.lms.exception.ResourceNotFoundException;
import com.lms.lms.repository.AssignmentRepository;
import com.lms.lms.repository.SubmissionRepository;
import com.lms.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    @Transactional
    public Submission createSubmission(SubmissionRequest request) {
        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (submissionRepository.existsByAssignmentIdAndStudent(request.getAssignmentId(), student)) {
            throw new RuntimeException("Submission already exists for this assignment");
        }

        Submission.SubmissionStatus status = Submission.SubmissionStatus.SUBMITTED;
        if (assignment.getDueDate() != null && LocalDateTime.now().isAfter(assignment.getDueDate())) {
            status = Submission.SubmissionStatus.LATE;
        }

        Submission submission = Submission.builder()
                .assignment(assignment)
                .student(student)
                .content(request.getContent())
                .attachmentUrl(request.getAttachmentUrl())
                .status(status)
                .build();

        return submissionRepository.save(submission);
    }

    public List<Submission> getSubmissionsByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    public List<Submission> getSubmissionsByStudent(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return submissionRepository.findByStudent(student);
    }

    public Submission getSubmissionById(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));
    }

    @Transactional
    public Submission updateSubmission(Long id, SubmissionRequest request) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));

        submission.setContent(request.getContent());
        submission.setAttachmentUrl(request.getAttachmentUrl());
        submission.setStatus(Submission.SubmissionStatus.RESUBMITTED);

        return submissionRepository.save(submission);
    }

    @Transactional
    public void deleteSubmission(Long id) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));
        submissionRepository.delete(submission);
    }
}