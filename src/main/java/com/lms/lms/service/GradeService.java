package com.lms.lms.service;

import com.lms.lms.dto.GradeRequest;
import com.lms.lms.entity.Grade;
import com.lms.lms.entity.Submission;
import com.lms.lms.entity.User;
import com.lms.lms.exception.ResourceNotFoundException;
import com.lms.lms.repository.GradeRepository;
import com.lms.lms.repository.SubmissionRepository;
import com.lms.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GradeService {

    private final GradeRepository gradeRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;

    @Transactional
    public Grade createGrade(GradeRequest request) {
        Submission submission = submissionRepository.findById(request.getSubmissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));

        User grader = userRepository.findById(request.getGradedBy())
                .orElseThrow(() -> new ResourceNotFoundException("Grader not found"));

        if (gradeRepository.findBySubmissionId(request.getSubmissionId()).isPresent()) {
            throw new RuntimeException("Grade already exists for this submission");
        }

        Grade grade = Grade.builder()
                .submission(submission)
                .gradedBy(grader)
                .score(request.getScore())
                .feedback(request.getFeedback())
                .build();

        submission.setStatus(Submission.SubmissionStatus.GRADED);
        submissionRepository.save(submission);

        return gradeRepository.save(grade);
    }

    public Grade getGradeBySubmission(Long submissionId) {
        return gradeRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));
    }

    public Grade getGradeById(Long id) {
        return gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));
    }

    @Transactional
    public Grade updateGrade(Long id, GradeRequest request) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));

        grade.setScore(request.getScore());
        grade.setFeedback(request.getFeedback());

        return gradeRepository.save(grade);
    }

    @Transactional
    public void deleteGrade(Long id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found"));

        Submission submission = grade.getSubmission();
        submission.setStatus(Submission.SubmissionStatus.SUBMITTED);
        submissionRepository.save(submission);

        gradeRepository.delete(grade);
    }
}