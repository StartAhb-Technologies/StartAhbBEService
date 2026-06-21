package startup.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.MeetingDto;
import startup.backend.dto.ParticipantDto;
import startup.backend.service.MeetingService;
import startup.backend.util.JwtTokenUtil;
import java.util.List;

@RestController
@RequestMapping("/meetings")
@RequiredArgsConstructor
public class MeetingController {
    
    private final MeetingService meetingService;
    private final JwtTokenUtil jwtUtil;
    
    @PostMapping
    public ResponseEntity<MeetingDto> createMeeting(@RequestBody MeetingDto dto, HttpServletRequest request) {
        try {
            Long userId = jwtUtil.getUserIdFromRequest(request);
            System.out.println("Creating meeting for userId: " + userId);
            System.out.println("Meeting DTO: " + dto);
            
            if (userId == null) {
                throw new RuntimeException("User ID not found in JWT token");
            }
            
            dto.setHostId(userId);
            MeetingDto result = meetingService.createMeeting(dto);
            System.out.println("Meeting created successfully: " + result.getMeetingId());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.err.println("Error creating meeting: " + e.getMessage());
            System.err.println("Error class: " + e.getClass().getSimpleName());
            e.printStackTrace();
            throw e;
        }
    }
    
    @PostMapping("/{identifier}/join")
    public ResponseEntity<MeetingDto> joinMeeting(
            @PathVariable String identifier,
            @RequestParam(required = false) String password,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return ResponseEntity.ok(meetingService.joinMeetingByIdOrCode(identifier, userId, password));
    }
    
    @PostMapping("/{meetingId}/admit")
    public ResponseEntity<Void> admitParticipant(
            @PathVariable String meetingId,
            @RequestParam Long participantId,
            @RequestParam Long hostId) {
        meetingService.admitParticipant(meetingId, participantId, hostId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{meetingId}/participant-action")
    public ResponseEntity<Void> updateParticipantStatus(
            @PathVariable String meetingId,
            @RequestParam Long userId,
            @RequestParam String action,
            @RequestBody(required = false) Object data) {
        meetingService.updateParticipantStatus(meetingId, userId, action, data);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{meetingId}/promote")
    public ResponseEntity<Void> promoteToCoHost(
            @PathVariable String meetingId,
            @RequestParam Long participantId,
            @RequestParam Long hostId) {
        meetingService.promoteToCoHost(meetingId, participantId, hostId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{meetingId}/end")
    public ResponseEntity<Void> endMeeting(
            @PathVariable String meetingId,
            @RequestParam Long hostId) {
        meetingService.endMeeting(meetingId, hostId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/upcoming")
    public ResponseEntity<List<MeetingDto>> getUpcomingMeetings(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return ResponseEntity.ok(meetingService.getUpcomingMeetings(userId));
    }
    
    @GetMapping("/history")
    public ResponseEntity<List<MeetingDto>> getPastMeetings(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return ResponseEntity.ok(meetingService.getPastMeetings(userId));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<MeetingDto> updateMeeting(@PathVariable Long id, @RequestBody MeetingDto dto, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        dto.setHostId(userId);
        return ResponseEntity.ok(meetingService.updateMeeting(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMeeting(@PathVariable Long id) {
        meetingService.deleteMeeting(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{meetingId}/lock")
    public ResponseEntity<Void> lockMeeting(@PathVariable String meetingId) {
        meetingService.lockMeeting(meetingId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{meetingId}/kick")
    public ResponseEntity<Void> kickUser(@PathVariable String meetingId, @RequestParam Long userId) {
        meetingService.kickUser(meetingId, userId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{meetingId}/participants")
    public ResponseEntity<List<ParticipantDto>> getParticipants(@PathVariable String meetingId) {
        return ResponseEntity.ok(meetingService.getParticipants(meetingId));
    }
    
    @PostMapping("/test")
    public ResponseEntity<String> testCreateMeeting(HttpServletRequest request) {
        try {
            Long userId = jwtUtil.getUserIdFromRequest(request);
            System.out.println("Test: Creating meeting for userId: " + userId);
            
            MeetingDto dto = new MeetingDto();
            dto.setTitle("Test Meeting");
            dto.setType(startup.backend.entity.Meeting.MeetingType.INSTANT);
            dto.setLobbyEnabled(false);
            dto.setHostId(userId);
            
            MeetingDto result = meetingService.createMeeting(dto);
            return ResponseEntity.ok("Meeting created successfully: " + result.getMeetingId());
        } catch (Exception e) {
            System.err.println("Test error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}