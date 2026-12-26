package startup.backend.meetinglanding.service;

import startup.backend.meetinglanding.dto.JoinMeetingRequest;

public interface JoinMeetingService {
    public String joinMeeting(JoinMeetingRequest joinMeetingRequest);
}
