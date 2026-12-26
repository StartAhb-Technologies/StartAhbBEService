package startup.backend.meetinglanding.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.NotificationEvent;
import startup.backend.meetinglanding.service.NotificationService;

@Service
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "notification",
            groupId = "notification-group"
    )
    public void consumeNotification(NotificationEvent event) {

        notificationService.createNotification(
                event.getRecipientEmail(),
                event.getMessage(),
                event.getMeetingId()
        );
    }
}