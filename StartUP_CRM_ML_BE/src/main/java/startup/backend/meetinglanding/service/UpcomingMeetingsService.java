package startup.backend.meetinglanding.service;

import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.UpcomingMeetingsDto;
import startup.backend.meetinglanding.entity.MeetingParticipants;
import startup.backend.meetinglanding.entity.NewMeeting;

import java.util.List;

public interface UpcomingMeetingsService {

    public List<UpcomingMeetingsDto> getUpcomingMeetings(String userEmail);
    public List<UpcomingMeetingsDto> getCalendarMeetings(String userEmail);
    public NewMeeting updateMeeting(
            String meetingId,
            NewMeeting updatedMeeting,
            String UserEmail
    );

    public List<MeetingParticipants> getParticipants(
            String meetingId,
            String UserEmail
    );

    public List<MeetingParticipants> addParticipants(
            String meetingId,
            List<String> participantEmails,
            String UserEmail
    );

    public void removeParticipants(
            String meetingId,
            List<String> participantEmails,
            String UserEmail
    );

    public void deleteMeeting(
            String meetingId,
            String UserName
    );
}




//package startup.backend.meetinglanding.service;
//
//import org.springframework.stereotype.Service;
//import startup.backend.meetinglanding.dto.UpcomingMeetingsDto;
//import startup.backend.meetinglanding.entity.MeetingParticipants;
//import startup.backend.meetinglanding.entity.NewMeeting;
//
//import java.util.List;
//
//public interface UpcomingMeetingsService {
//
//    public List<UpcomingMeetingsDto> getUpcomingMeetings();
//    public List<UpcomingMeetingsDto> getCalendarMeetings();
//    public NewMeeting updateMeeting(
//            String meetingId,
//            NewMeeting updatedMeeting,
//            String UserEmail
//    );
//
//    public List<MeetingParticipants> getParticipants(
//            String meetingId,
//            String UserEmail
//    );
//
//    public List<MeetingParticipants> addParticipants(
//            String meetingId,
//            List<String> participantEmails,
//            String UserEmail
//    );
//
//    public void removeParticipants(
//            String meetingId,
//            List<String> participantEmails,
//            String UserEmail
//    );
//
//    public void deleteMeeting(
//            String meetingId,
//            String UserName
//    );
//}
