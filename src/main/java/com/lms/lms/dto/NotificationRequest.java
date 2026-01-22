package com.lms.lms.dto;

import com.lms.lms.entity.Notification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Title is required")
    private String title;

    private String message;

    @NotNull(message = "Type is required")
    private Notification.NotificationType type;

    private String relatedEntityType;

    private Long relatedEntityId;
}