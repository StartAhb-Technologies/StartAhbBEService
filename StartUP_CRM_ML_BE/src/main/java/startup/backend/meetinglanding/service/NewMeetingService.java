package startup.backend.meetinglanding.service;

import startup.backend.meetinglanding.dto.ScheduleMeetingRequest;
import startup.backend.meetinglanding.entity.NewMeeting;

import java.util.List;

public interface NewMeetingService {
    NewMeeting scheduleNewMeeting(ScheduleMeetingRequest scheduleMeetingRequest, String userEmail);
    List<NewMeeting> getMeetings();
}
