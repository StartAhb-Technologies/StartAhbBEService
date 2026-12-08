package startup.backend.meetinglanding.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import startup.backend.meetinglanding.dto.MeetingDto;
import startup.backend.meetinglanding.service.MeetingService;

@RestController
@RequestMapping("/api/v1/meetings")
@RequiredArgsConstructor
public class MeetingController{

    private final MeetingService meetingService;


    @PostMapping
    public ResponseEntity<MeetingDto> createMeeting(@RequestBody MeetingDto dto) {
        return ResponseEntity.ok(meetingService.createMeeting(dto));
    }


    @PostMapping("/{meetingId}/join")
    public ResponseEntity<MeetingDto> joinMeeting(@PathVariable String meetingId, @RequestParam Long userId) {
        return ResponseEntity.ok(meetingService.joinMeeting(meetingId, userId));
    }


    @GetMapping("/upcoming")
    public ResponseEntity<List<MeetingDto>> getUpcomingMeetings(@RequestParam Long userId) {
        return ResponseEntity.ok(meetingService.getUpcomingMeetings(userId));
    }


    @GetMapping("/history")
    public ResponseEntity<List<MeetingDto>> getPastMeetings(@RequestParam Long userId) {
        return ResponseEntity.ok(meetingService.getPastMeetings(userId));
    }


    @PutMapping("/{id}")
    public ResponseEntity<MeetingDto> updateMeeting(@PathVariable Long id, @RequestBody MeetingDto dto) {
        return ResponseEntity.ok(meetingService.updateMeeting(id, dto));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMeeting(@PathVariable Long id) {
        meetingService.deleteMeeting(id);
        return ResponseEntity.noContent().build();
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
}
