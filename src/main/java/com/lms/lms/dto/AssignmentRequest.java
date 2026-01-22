package com.lms.lms.dto;

import com.lms.lms.entity.Assignment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Module ID is required")
    private Long moduleId;

    private LocalDateTime dueDate;

    private Integer maxScore;

    private Assignment.AssignmentType type;

    private String attachmentUrl;
}