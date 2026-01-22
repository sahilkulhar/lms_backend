package com.lms.lms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Module ID is required")
    private Long moduleId;

    private Integer timeLimit;

    private Integer totalMarks;

    private Integer passingMarks;

    private Boolean randomizeQuestions;

    private Integer maxAttempts;

    private LocalDateTime availableFrom;

    private LocalDateTime availableUntil;
}