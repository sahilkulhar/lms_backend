package com.lms.lms.controller;

import com.lms.lms.dto.AnalyticsResponse;
import com.lms.lms.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/system")
    public ResponseEntity<AnalyticsResponse> getSystemAnalytics() {
        return ResponseEntity.ok(analyticsService.getSystemAnalytics());
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<Map<String, Object>> getCourseAnalytics(@PathVariable Long courseId) {
        return ResponseEntity.ok(analyticsService.getCourseAnalytics(courseId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getStudentAnalytics(@PathVariable Long studentId) {
        return ResponseEntity.ok(analyticsService.getStudentAnalytics(studentId));
    }

    // Additional endpoints
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<Map<String, Object>> getInstructorAnalytics(@PathVariable Long instructorId) {
        return ResponseEntity.ok(analyticsService.getInstructorAnalytics(instructorId));
    }

    @GetMapping("/trends/enrollments")
    public ResponseEntity<Map<String, Long>> getEnrollmentTrends() {
        return ResponseEntity.ok(analyticsService.getEnrollmentTrends());
    }

    @GetMapping("/course/{courseId}/grade-distribution")
    public ResponseEntity<Map<String, Object>> getGradeDistribution(@PathVariable Long courseId) {
        return ResponseEntity.ok(analyticsService.getGradeDistribution(courseId));
    }
}