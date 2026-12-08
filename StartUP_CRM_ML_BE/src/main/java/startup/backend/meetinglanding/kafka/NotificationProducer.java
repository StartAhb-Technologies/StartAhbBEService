package startup.backend.meetinglanding.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.NotificationEvent;

@Service
@RequiredArgsConstructor
public class NotificationProducer {

    private static final String TOPIC = "notification";
    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;
    public void sendNotification(NotificationEvent event) {
        kafkaTemplate.send(
                TOPIC,
                event.getRecipientEmail(),
                event
        );
    }
}