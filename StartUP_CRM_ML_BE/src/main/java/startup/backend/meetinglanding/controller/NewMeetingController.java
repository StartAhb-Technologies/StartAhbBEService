package startup.backend.meetinglanding.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import startup.backend.meetinglanding.dto.ScheduleMeetingRequest;
import startup.backend.meetinglanding.entity.NewMeeting;
import startup.backend.meetinglanding.security.CustomUserDetails;
import startup.backend.meetinglanding.service.NewMeetingService;

import java.util.List;

@RestController
@RequestMapping("/api/newMeeting")
public class NewMeetingController {

    @Autowired
    private NewMeetingService newMeetingService;

    @PostMapping("/scheduleMeeting")
    public NewMeeting scheduleNewMeeting(@RequestBody ScheduleMeetingRequest scheduleMeetingRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = (authentication.getPrincipal() instanceof CustomUserDetails cud)
                ? cud.getEmail()
                : authentication.getName();
        return newMeetingService.scheduleNewMeeting(scheduleMeetingRequest, userEmail);
    }

    @GetMapping("/meetings")
    public ResponseEntity<List<NewMeeting>> getMeetings() {
        return ResponseEntity.ok(newMeetingService.getMeetings());
    }
}