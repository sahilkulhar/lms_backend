package com.lms.lms.service;

import com.lms.lms.dto.ProgressResponse;
import com.lms.lms.entity.Lesson;
import com.lms.lms.entity.Progress;
import com.lms.lms.entity.User;
import com.lms.lms.exception.ResourceNotFoundException;
import com.lms.lms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private final ProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    private final SubmissionRepository submissionRepository;
    private final GradeRepository gradeRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public Progress markLessonStarted(Long studentId, Long lessonId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        Progress progress = progressRepository.findByStudentAndLessonId(student, lessonId)
                .orElse(Progress.builder()
                        .student(student)
                        .lesson(lesson)
                        .completed(false)
                        .completionPercentage(0.0)
                        .build());

        return progressRepository.save(progress);
    }

    @Transactional
    public Progress updateLessonProgress(Long studentId, Long lessonId, Double completionPercentage) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Progress progress = progressRepository.findByStudentAndLessonId(student, lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Progress not found"));

        progress.setCompletionPercentage(completionPercentage);

        if (completionPercentage >= 100.0) {
            progress.setCompleted(true);
            progress.setCompletedAt(LocalDateTime.now());
        }

        return progressRepository.save(progress);
    }

    @Transactional
    public Progress markLessonCompleted(Long studentId, Long lessonId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        Progress progress = progressRepository.findByStudentAndLessonId(student, lessonId)
                .orElse(Progress.builder()
                        .student(student)
                        .lesson(lesson)
                        .build());

        progress.setCompleted(true);
        progress.setCompletionPercentage(100.0);
        progress.setCompletedAt(LocalDateTime.now());

        return progressRepository.save(progress);
    }

    public List<Progress> getStudentProgress(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return progressRepository.findByStudent(student);
    }

    public ProgressResponse getCourseProgress(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        // Get lesson progress
        Long totalLessons = progressRepository.countTotalLessonsByCourse(courseId);
        Long completedLessons = progressRepository.countCompletedLessonsByCourse(courseId, student);

        Double completionPercentage = totalLessons > 0
                ? (completedLessons.doubleValue() / totalLessons) * 100
                : 0.0;

        // Get assignment/submission info
        List<com.lms.lms.entity.Submission> submissions = submissionRepository.findByStudent(student);
        long courseSubmissions = submissions.stream()
                .filter(s -> s.getAssignment().getModule().getCourse().getId().equals(courseId))
                .count();

        // Calculate average grade
        Double averageGrade = submissions.stream()
                .filter(s -> s.getAssignment().getModule().getCourse().getId().equals(courseId))
                .filter(s -> s.getGrade() != null)
                .mapToDouble(s -> s.getGrade().getScore())
                .average()
                .orElse(0.0);

        return ProgressResponse.builder()
                .courseId(courseId)
                .courseName(courseRepository.findById(courseId)
                        .orElseThrow(() -> new ResourceNotFoundException("Course not found"))
                        .getTitle())
                .totalLessons(totalLessons)
                .completedLessons(completedLessons)
                .completionPercentage(completionPercentage)
                .totalAssignments((int) courseSubmissions)
                .completedAssignments((int) submissions.stream()
                        .filter(s -> s.getAssignment().getModule().getCourse().getId().equals(courseId))
                        .filter(s -> s.getStatus() == com.lms.lms.entity.Submission.SubmissionStatus.GRADED)
                        .count())
                .averageGrade(averageGrade)
                .build();
    }
}