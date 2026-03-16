package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import startup.backend.entity.Notification;
import startup.backend.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class NotificationService   {

    private final NotificationRepository notificationRepository;

    public void sendNotification(Long senderId, Long receiverId, String message) {
        Notification n = new Notification(null, senderId, receiverId, message, false, LocalDateTime.now());
        notificationRepository.save(n);
    }

    public List<Notification> getByReceiver(Long receiverId) {
        return notificationRepository.findByReceiverId(receiverId);   // or OrderByCreatedAtDesc
    }
}




