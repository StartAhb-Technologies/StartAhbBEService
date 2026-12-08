package startup.backend.meetinglanding.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeetingInvitationEvent {

    private String meetingTitle;
    private String recipientEmail;
    private String meetingId;
    private String date;
    private String startTime;
    private String endTime;
    private String duration;

}