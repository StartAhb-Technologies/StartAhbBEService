package startup.backend.meetinglanding.service;

import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.entity.Notification;
import startup.backend.meetinglanding.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void createNotification(String recipientEmail, String message, String meetingId) {
        Notification notification = new Notification();
        notification.setRecipientEmail(recipientEmail);
        notification.setMessage(message);
        notification.setMeetingId(meetingId);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    @Override
    public List<Notification> getMyNotifications(String userEmail) {
        return notificationRepository.findByRecipientEmailOrderByCreatedAtDesc(userEmail);
    }

    @Override
    public void markAsRead(Long notificationId, String userEmail) {
        Notification notification = notificationRepository.findByIdAndRecipientEmail(notificationId, userEmail)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Override
    public void markAllAsRead(String userEmail) {
        List<Notification> notifications = notificationRepository.findByRecipientEmailOrderByCreatedAtDesc(userEmail);
        notifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(notifications);
    }
}