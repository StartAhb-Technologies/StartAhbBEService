package startup.backend.meetinglanding.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.meetinglanding.dto.JoinMeetingRequest;
import startup.backend.meetinglanding.service.JoinMeetingService;

@RestController
@RequestMapping("/api/joinMeeting")
public class JoinMeetingController {

    @Autowired
    private JoinMeetingService joinMeetingService;

    @PostMapping("/join")
    public ResponseEntity<String> joinMeetingRoom(@RequestBody JoinMeetingRequest joinMeetingRequest){
        return ResponseEntity.ok(joinMeetingService.joinMeeting(joinMeetingRequest));
    }
}
