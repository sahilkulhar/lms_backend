package com.lms.lms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsResponse {
    private Long totalStudents;
    private Long totalCourses;
    private Long totalEnrollments;
    private Long activeEnrollments;
    private Double averageCompletionRate;
    private Map<String, Long> enrollmentsByStatus;
    private Map<String, Double> averageGradesByCourse;
    private Map<String, Long> submissionsByStatus;
}