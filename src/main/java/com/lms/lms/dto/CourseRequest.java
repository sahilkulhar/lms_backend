package com.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Course code is required")
    private String courseCode;

    @NotNull(message = "Instructor ID is required")
    private Long instructorId;

    private Integer credits;

    private Integer capacity;
}