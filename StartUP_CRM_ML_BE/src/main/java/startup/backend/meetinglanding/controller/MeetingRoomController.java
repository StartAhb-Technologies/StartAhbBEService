package startup.backend.meetinglanding.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import startup.backend.meetinglanding.dto.MeetingAttendanceDto;
import startup.backend.meetinglanding.dto.MeetingParticipantsResponse;
import startup.backend.meetinglanding.dto.MeetingRoomPersonResponse;
import startup.backend.meetinglanding.entity.MeetingAttendance;
import startup.backend.meetinglanding.entity.User;
import startup.backend.meetinglanding.service.MeetingRoomService;
import startup.backend.meetinglanding.util.JwtTokenUtil;

import java.util.List;

@RestController
@RequestMapping("/api/meetingRoom")
@RequiredArgsConstructor
public class MeetingRoomController {

    private final MeetingRoomService meetingRoomService;
    private final JwtTokenUtil jwtTokenUtil;

    @PostMapping("/{meetingId}/join")
    public ResponseEntity<MeetingAttendance> joinMeetingRoom(@PathVariable String meetingId, HttpServletRequest request) {
        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();
        MeetingAttendance attendance = meetingRoomService.joinMeetingRoom(meetingId, userEmail);
        return ResponseEntity.ok(attendance);
    }

    @PostMapping("/{meetingId}/leave")
    public ResponseEntity<MeetingAttendance> leaveMeetingRoom(@PathVariable String meetingId, HttpServletRequest request) {
        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();
        MeetingAttendance attendance = meetingRoomService.leaveMeetingRoom(meetingId, userEmail);
        return ResponseEntity.ok(attendance);
    }

    @GetMapping("/{meetingId}/people")
    public ResponseEntity<List<MeetingRoomPersonResponse>> getActiveParticipants(@PathVariable String meetingId) {
        List<MeetingRoomPersonResponse> participants = meetingRoomService.getActiveParticipants(meetingId);
        return ResponseEntity.ok(participants);
    }

    @GetMapping("/{meetingId}/participantsStatus")
    public ResponseEntity<MeetingParticipantsResponse> getMeetingParticipants(@PathVariable String meetingId) {
        MeetingParticipantsResponse response = meetingRoomService.getMeetingParticipants(meetingId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{meetingId}/attendance")
    public ResponseEntity<List<MeetingAttendanceDto>> getAttendance(@PathVariable String meetingId) {
        List<MeetingAttendanceDto> attendance = meetingRoomService.getAttendance(meetingId);
        return ResponseEntity.ok(attendance);
    }
}