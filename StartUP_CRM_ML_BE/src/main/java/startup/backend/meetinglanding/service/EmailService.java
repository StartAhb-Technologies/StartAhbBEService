package startup.backend.meetinglanding.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.MeetingInvitationEvent;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    public void sendMeetingInvitation(MeetingInvitationEvent event) {
        SimpleMailMessage smm = new SimpleMailMessage();
        smm.setTo(event.getRecipientEmail());
        smm.setSubject("Meeting Invitation: " + event.getMeetingId());
        smm.setText(
                "Hello,\n\n" +
                        "You have been invited to a meeting.\n\n" +
                        "Meeting Title: " + event.getMeetingTitle() + "\n" +
                        "Date: " + event.getDate() + "\n" +
                        "StartTime: " + event.getStartTime() + "\n" +
                        "EndTime: " + event.getEndTime() + "\n" +
                        "Duration: " + event.getDuration() + "\n" +
                        "Meeting ID: " + event.getMeetingId() + "\n\n" +
                        "Please join the meeting using the meeting ID.\n\n" +
                        "Thank you."
        );
        mailSender.send(smm);
    }
}