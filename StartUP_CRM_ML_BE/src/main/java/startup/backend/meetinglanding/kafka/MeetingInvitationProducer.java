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
        kafkaTemplate.send(
                TOPIC,
                event.getRecipientEmail(),
                event
        );
    }
}