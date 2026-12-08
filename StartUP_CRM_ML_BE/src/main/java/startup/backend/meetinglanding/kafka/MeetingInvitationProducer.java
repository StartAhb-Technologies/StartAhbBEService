package startup.backend.meetinglanding.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.MeetingInvitationEvent;

@Service
@RequiredArgsConstructor
public class MeetingInvitationProducer {

    private static final String TOPIC = "meeting-invitation";
    private final KafkaTemplate<String, MeetingInvitationEvent> kafkaTemplate;
    public void sendMeetingInvitation(MeetingInvitationEvent event) {
        try {
            kafkaTemplate.send(
                    TOPIC,
                    event.getRecipientEmail(),
                    event
            ).whenComplete((res, ex) -> {
                if (ex != null) {
                    System.err.println("Kafka meeting invitation skipped/failed: " + ex.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Kafka meeting invitation failed: " + e.getMessage());
        }
    }
}