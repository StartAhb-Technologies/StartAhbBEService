package startup.backend.meetinglanding.service;

import startup.backend.meetinglanding.entity.Notification;

import java.util.List;

public interface NotificationService {
    void createNotification(
            String recipientEmail,
            String message,
            String meetingId
    );
    List<Notification> getMyNotifications(String userEmail);
    void markAsRead(Long notificationId, String userEmail);
    void markAllAsRead(String userEmail);
}
