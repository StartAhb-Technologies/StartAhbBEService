package startup.backend.meetinglanding.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.MeetingInvitationEvent;
import startup.backend.meetinglanding.service.EmailService;

@Service
@RequiredArgsConstructor
public class MeetingInvitationConsumer {

    private final EmailService emailService;

    @KafkaListener(
            topics = "meeting-invitation",
            groupId = "meeting-email-group"
    )
    public void consumeMeetingInvitation(MeetingInvitationEvent event) {
        emailService.sendMeetingInvitation(event);
    }
}