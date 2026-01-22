package com.lms.lms.dto;

import com.lms.lms.entity.Lesson;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LessonRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String content;

    @NotNull(message = "Module ID is required")
    private Long moduleId;

    @NotNull(message = "Order index is required")
    private Integer orderIndex;

    private Lesson.LessonType type;

    private String videoUrl;

    private String resourceUrl;

    private Integer durationMinutes;
}