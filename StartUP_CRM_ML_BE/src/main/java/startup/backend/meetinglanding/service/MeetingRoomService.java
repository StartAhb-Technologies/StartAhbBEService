package startup.backend.meetinglanding.service;

import org.springframework.core.io.Resource;
import startup.backend.meetinglanding.dto.*;
import startup.backend.meetinglanding.entity.ChatMessage;
import startup.backend.meetinglanding.entity.MeetingAttendance;
import startup.backend.meetinglanding.entity.MeetingRecording;

import java.util.List;

public interface MeetingRoomService {

    MeetingAttendance joinMeetingRoom(String meetingId, String userEmail);
    MeetingAttendance leaveMeetingRoom(String meetingId, String userEmail);
    List<MeetingRoomPersonResponse> getActiveParticipants(String meetingId);
    MeetingParticipantsResponse getMeetingParticipants(String meetingId);

    ChatMessage saveMessage(String meetingId, String senderEmail, String message);
    List<ChatMessageDto> getChatHistory(String meetingId);
    List<MeetingAttendanceDto>  getAttendance(String meetingId);
}