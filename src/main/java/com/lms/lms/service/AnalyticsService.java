package com.lms.lms.service;

import com.lms.lms.dto.AnalyticsResponse;
import com.lms.lms.entity.Enrollment;
import com.lms.lms.entity.Submission;
import com.lms.lms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final GradeRepository gradeRepository;

    public AnalyticsResponse getSystemAnalytics() {
        // Total counts
        Long totalStudents = userRepository.count();
        Long totalCourses = courseRepository.count();
        Long totalEnrollments = enrollmentRepository.count();

        // Active enrollments
        List<Enrollment> enrollments = enrollmentRepository.findAll();
        Long activeEnrollments = enrollments.stream()
                .filter(e -> e.getStatus() == Enrollment.EnrollmentStatus.ACTIVE)
                .count();

        // Average completion rate
        Double averageCompletionRate = enrollments.stream()
                .mapToDouble(Enrollment::getProgress)
                .average()
                .orElse(0.0);

        // Enrollments by status
        Map<String, Long> enrollmentsByStatus = enrollments.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getStatus().name(),
                        Collectors.counting()
                ));

        // Average grades by course
        Map<String, Double> averageGradesByCourse = new HashMap<>();
        List<com.lms.lms.entity.Course> courses = courseRepository.findAll();

        courses.forEach(course -> {
            Double avgGrade = submissionRepository.findAll().stream()
                    .filter(s -> s.getAssignment().getModule().getCourse().getId().equals(course.getId()))
                    .filter(s -> s.getGrade() != null)
                    .mapToDouble(s -> s.getGrade().getScore())
                    .average()
                    .orElse(0.0);
            averageGradesByCourse.put(course.getTitle(), avgGrade);
        });

        // Submissions by status
        List<Submission> submissions = submissionRepository.findAll();
        Map<String, Long> submissionsByStatus = submissions.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getStatus().name(),
                        Collectors.counting()
                ));

        return AnalyticsResponse.builder()
                .totalStudents(totalStudents)
                .totalCourses(totalCourses)
                .totalEnrollments(totalEnrollments)
                .activeEnrollments(activeEnrollments)
                .averageCompletionRate(averageCompletionRate)
                .enrollmentsByStatus(enrollmentsByStatus)
                .averageGradesByCourse(averageGradesByCourse)
                .submissionsByStatus(submissionsByStatus)
                .build();
    }

    public Map<String, Object> getCourseAnalytics(Long courseId) {
        Map<String, Object> analytics = new HashMap<>();

        // Enrollment stats
        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(courseId);
        analytics.put("totalEnrollments", enrollments.size());
        analytics.put("activeEnrollments", enrollments.stream()
                .filter(e -> e.getStatus() == Enrollment.EnrollmentStatus.ACTIVE)
                .count());
        analytics.put("completedEnrollments", enrollments.stream()
                .filter(e -> e.getStatus() == Enrollment.EnrollmentStatus.COMPLETED)
                .count());

        // Average progress
        Double avgProgress = enrollments.stream()
                .mapToDouble(Enrollment::getProgress)
                .average()
                .orElse(0.0);
        analytics.put("averageProgress", avgProgress);

        // Submission stats
        List<Submission> submissions = submissionRepository.findAll().stream()
                .filter(s -> s.getAssignment().getModule().getCourse().getId().equals(courseId))
                .collect(Collectors.toList());

        analytics.put("totalSubmissions", submissions.size());
        analytics.put("gradedSubmissions", submissions.stream()
                .filter(s -> s.getStatus() == Submission.SubmissionStatus.GRADED)
                .count());

        // Average grade
        Double avgGrade = submissions.stream()
                .filter(s -> s.getGrade() != null)
                .mapToDouble(s -> s.getGrade().getScore())
                .average()
                .orElse(0.0);
        analytics.put("averageGrade", avgGrade);

        return analytics;
    }

    public Map<String, Object> getStudentAnalytics(Long studentId) {
        Map<String, Object> analytics = new HashMap<>();

        com.lms.lms.entity.User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Enrollment stats
        List<Enrollment> enrollments = enrollmentRepository.findByStudent(student);
        analytics.put("totalCourses", enrollments.size());
        analytics.put("activeCourses", enrollments.stream()
                .filter(e -> e.getStatus() == Enrollment.EnrollmentStatus.ACTIVE)
                .count());
        analytics.put("completedCourses", enrollments.stream()
                .filter(e -> e.getStatus() == Enrollment.EnrollmentStatus.COMPLETED)
                .count());

        // Average progress across all courses
        Double avgProgress = enrollments.stream()
                .mapToDouble(Enrollment::getProgress)
                .average()
                .orElse(0.0);
        analytics.put("averageProgress", avgProgress);

        // Submission and grade stats
        List<Submission> submissions = submissionRepository.findByStudent(student);
        analytics.put("totalSubmissions", submissions.size());
        analytics.put("gradedSubmissions", submissions.stream()
                .filter(s -> s.getStatus() == Submission.SubmissionStatus.GRADED)
                .count());
        analytics.put("pendingSubmissions", submissions.stream()
                .filter(s -> s.getStatus() == Submission.SubmissionStatus.SUBMITTED)
                .count());
        analytics.put("lateSubmissions", submissions.stream()
                .filter(s -> s.getStatus() == Submission.SubmissionStatus.LATE)
                .count());

        // Calculate average grade across all submissions
        Double avgGrade = submissions.stream()
                .filter(s -> s.getGrade() != null)
                .mapToDouble(s -> s.getGrade().getScore())
                .average()
                .orElse(0.0);
        analytics.put("averageGrade", avgGrade);

        // Highest and lowest grades
        Double highestGrade = submissions.stream()
                .filter(s -> s.getGrade() != null)
                .mapToDouble(s -> s.getGrade().getScore())
                .max()
                .orElse(0.0);
        analytics.put("highestGrade", highestGrade);

        Double lowestGrade = submissions.stream()
                .filter(s -> s.getGrade() != null)
                .mapToDouble(s -> s.getGrade().getScore())
                .min()
                .orElse(0.0);
        analytics.put("lowestGrade", lowestGrade);

        // Performance by course
        Map<String, Double> gradesByCourse = new HashMap<>();
        enrollments.forEach(enrollment -> {
            Long courseId = enrollment.getCourse().getId();
            String courseName = enrollment.getCourse().getTitle();

            Double courseAvgGrade = submissions.stream()
                    .filter(s -> s.getAssignment().getModule().getCourse().getId().equals(courseId))
                    .filter(s -> s.getGrade() != null)
                    .mapToDouble(s -> s.getGrade().getScore())
                    .average()
                    .orElse(0.0);

            gradesByCourse.put(courseName, courseAvgGrade);
        });
        analytics.put("gradesByCourse", gradesByCourse);

        return analytics;
    }

    // Additional analytics methods

    public Map<String, Object> getInstructorAnalytics(Long instructorId) {
        Map<String, Object> analytics = new HashMap<>();

        com.lms.lms.entity.User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new RuntimeException("Instructor not found"));

        // Courses taught
        List<com.lms.lms.entity.Course> courses = courseRepository.findByInstructor(instructor);
        analytics.put("totalCourses", courses.size());
        analytics.put("activeCourses", courses.stream()
                .filter(com.lms.lms.entity.Course::getActive)
                .count());

        // Total students across all courses
        Long totalStudents = courses.stream()
                .mapToLong(c -> enrollmentRepository.findByCourseId(c.getId()).size())
                .sum();
        analytics.put("totalStudents", totalStudents);

        // Average enrollment per course
        Double avgEnrollment = courses.isEmpty() ? 0.0 :
                totalStudents.doubleValue() / courses.size();
        analytics.put("averageEnrollmentPerCourse", avgEnrollment);

        return analytics;
    }

    public Map<String, Long> getEnrollmentTrends() {
        Map<String, Long> trends = new HashMap<>();

        List<Enrollment> allEnrollments = enrollmentRepository.findAll();

        // Group by month (you can customize this based on your needs)
        Map<String, Long> enrollmentsByMonth = allEnrollments.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getEnrolledAt().getYear() + "-" +
                                String.format("%02d", e.getEnrolledAt().getMonthValue()),
                        Collectors.counting()
                ));

        return enrollmentsByMonth;
    }

    public Map<String, Object> getGradeDistribution(Long courseId) {
        Map<String, Object> distribution = new HashMap<>();

        List<Submission> submissions = submissionRepository.findAll().stream()
                .filter(s -> s.getAssignment().getModule().getCourse().getId().equals(courseId))
                .filter(s -> s.getGrade() != null)
                .collect(Collectors.toList());

        // Grade ranges: A (90-100), B (80-89), C (70-79), D (60-69), F (0-59)
        long gradeA = submissions.stream()
                .filter(s -> s.getGrade().getScore() >= 90)
                .count();
        long gradeB = submissions.stream()
                .filter(s -> s.getGrade().getScore() >= 80 && s.getGrade().getScore() < 90)
                .count();
        long gradeC = submissions.stream()
                .filter(s -> s.getGrade().getScore() >= 70 && s.getGrade().getScore() < 80)
                .count();
        long gradeD = submissions.stream()
                .filter(s -> s.getGrade().getScore() >= 60 && s.getGrade().getScore() < 70)
                .count();
        long gradeF = submissions.stream()
                .filter(s -> s.getGrade().getScore() < 60)
                .count();

        distribution.put("A (90-100)", gradeA);
        distribution.put("B (80-89)", gradeB);
        distribution.put("C (70-79)", gradeC);
        distribution.put("D (60-69)", gradeD);
        distribution.put("F (0-59)", gradeF);

        return distribution;
    }
}