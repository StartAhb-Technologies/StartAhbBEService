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
        try {
            kafkaTemplate.send(
                    TOPIC,
                    event.getRecipientEmail(),
                    event
            ).whenComplete((res, ex) -> {
                if (ex != null) {
                    System.err.println("Kafka notification skipped/failed: " + ex.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Kafka notification failed: " + e.getMessage());
        }
    }
}