package startup.backend.meetinglanding.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.JoinMeetingRequest;
import startup.backend.meetinglanding.entity.NewMeeting;
import startup.backend.meetinglanding.repository.JoinMeetingRepository;

import java.time.LocalDateTime;

@Service
public class JoinMeetingServiceImpl implements  JoinMeetingService{

    @Autowired
    private JoinMeetingRepository joinMeetingRepository;

    @Override
    public String joinMeeting(JoinMeetingRequest joinMeetingRequest) {

        NewMeeting meeting = joinMeetingRepository.findByMeetingId(joinMeetingRequest.getMeeting_id())
                                                  .orElseThrow(() -> new RuntimeException("Invalid Meeting ID"));

        LocalDateTime localDateTime = LocalDateTime.now();
        LocalDateTime meetingStart = meeting.getDate().toLocalDate().atTime(meeting.getStartTime());
        LocalDateTime meetingEnd = meeting.getDate().toLocalDate().atTime(meeting.getEndTime());

        if(localDateTime.isBefore(meetingStart)){
            throw new RuntimeException("Meeting has not started yet. Will start at: " + meeting.getStartTime());
        }

        if(localDateTime.isAfter(meetingEnd)){
            throw  new RuntimeException("Meeting was already ended.");
        }

        return "Successfully joined meeting " + meeting.getMeetingId();
    }
}
