package com.lms.lms.service;

import com.lms.lms.dto.NotificationRequest;
import com.lms.lms.entity.Notification;
import com.lms.lms.entity.User;
import com.lms.lms.exception.ResourceNotFoundException;
import com.lms.lms.repository.NotificationRepository;
import com.lms.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public Notification createNotification(NotificationRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Notification notification = Notification.builder()
                .user(user)
                .title(request.getTitle())
                .message(request.getMessage())
                .type(request.getType())
                .relatedEntityType(request.getRelatedEntityType())
                .relatedEntityId(request.getRelatedEntityId())
                .isRead(false)
                .build();

        return notificationRepository.save(notification);
    }

    public List<Notification> getUserNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }

    public Long getUnreadCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    @Transactional
    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        notification.setIsRead(true);
        notification.setReadAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Notification> unreadNotifications =
                notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);

        unreadNotifications.forEach(notification -> {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        });

        notificationRepository.saveAll(unreadNotifications);
    }

    @Transactional
    public void deleteNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        notificationRepository.delete(notification);
    }

    // Helper method to create notifications for common events
    @Transactional
    public void notifyAssignmentDue(User student, Long assignmentId, String assignmentTitle) {
        Notification notification = Notification.builder()
                .user(student)
                .title("Assignment Due Soon")
                .message("Assignment '" + assignmentTitle + "' is due soon")
                .type(Notification.NotificationType.ASSIGNMENT_DUE)
                .relatedEntityType("ASSIGNMENT")
                .relatedEntityId(assignmentId)
                .isRead(false)
                .build();

        notificationRepository.save(notification);
    }

    @Transactional
    public void notifyGradePosted(User student, Long submissionId, String assignmentTitle) {
        Notification notification = Notification.builder()
                .user(student)
                .title("Grade Posted")
                .message("Your grade for '" + assignmentTitle + "' has been posted")
                .type(Notification.NotificationType.GRADE_POSTED)
                .relatedEntityType("SUBMISSION")
                .relatedEntityId(submissionId)
                .isRead(false)
                .build();

        notificationRepository.save(notification);
    }
}