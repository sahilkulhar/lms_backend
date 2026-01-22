package com.lms.lms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private String courseCode;
    private String instructorName;
    private Long instructorId;
    private Integer credits;
    private Integer capacity;
    private Integer enrolledStudents;
    private Boolean active;
    private LocalDateTime createdAt;
}