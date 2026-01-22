package com.lms.lms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressResponse {
    private Long courseId;
    private String courseName;
    private Long totalLessons;
    private Long completedLessons;
    private Double completionPercentage;
    private Integer totalAssignments;
    private Integer completedAssignments;
    private Double averageGrade;
}