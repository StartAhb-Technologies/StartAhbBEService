package startup.backend.meetinglanding.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import startup.backend.meetinglanding.dto.UpcomingMeetingsDto;
import startup.backend.meetinglanding.entity.MeetingParticipants;
import startup.backend.meetinglanding.entity.NewMeeting;
import startup.backend.meetinglanding.entity.User;
import startup.backend.meetinglanding.service.UpcomingMeetingsService;
import startup.backend.meetinglanding.util.JwtTokenUtil;

import java.util.List;

@RestController
@RequestMapping("/api/upcomingMeetings")
public class UpcomingMeetingsController {

    @Autowired
    private  UpcomingMeetingsService upcomingMeetingsService;
    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @GetMapping("/upcoming")
    public ResponseEntity<List<UpcomingMeetingsDto>> getUpcomingMeetings(HttpServletRequest request) {
        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();
        return ResponseEntity.ok(upcomingMeetingsService.getUpcomingMeetings(userEmail));
    }
    @GetMapping("/calendar")
    public ResponseEntity<List<UpcomingMeetingsDto>> getCalendarMeetings(
            HttpServletRequest request) {

        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();

        return ResponseEntity.ok(
                upcomingMeetingsService.getCalendarMeetings(userEmail)
        );
    }
    @PutMapping("/{meetingId}/update")
    public ResponseEntity<?> updateMeeting(
            @PathVariable String meetingId,
            @RequestBody NewMeeting updateMeeting,
            HttpServletRequest request) {
        try {
            User currentUser = jwtTokenUtil.getCurrentUser(request);
            String userEmail = currentUser.getEmail();
            NewMeeting meeting = upcomingMeetingsService.updateMeeting(meetingId, updateMeeting, userEmail);
            System.out.println("Meeting host email: " + meeting.getHostEmail());
            return ResponseEntity.ok(meeting);
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @GetMapping("/{meetingId}/getParticipants")
    public ResponseEntity<?> getParticipants(
            @PathVariable String meetingId,
            HttpServletRequest request) {
        try {
            User currentUser = jwtTokenUtil.getCurrentUser(request);
            String userEmail = currentUser.getEmail();
            List<MeetingParticipants> participants = upcomingMeetingsService.getParticipants(meetingId, userEmail);
            return ResponseEntity.ok(participants);
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @PostMapping("/{meetingId}/addParticipants")
    public ResponseEntity<?> addParticipants(
            @PathVariable String meetingId,
            @RequestParam List<String> participantEmails,
            HttpServletRequest request) {
        try {
            User currentUser = jwtTokenUtil.getCurrentUser(request);
            String userEmail = currentUser.getEmail();
            List<MeetingParticipants> participant = upcomingMeetingsService.addParticipants(meetingId, participantEmails, userEmail);
            return ResponseEntity.ok(participant);
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @Transactional
    @DeleteMapping("/{meetingId}/removeParticipants")
    public ResponseEntity<?> removeParticipants(
            @PathVariable String meetingId,
            @RequestParam List<String> participantEmails,
            HttpServletRequest request) {
        try {
            User currentUser = jwtTokenUtil.getCurrentUser(request);
            String userEmail = currentUser.getEmail();
            upcomingMeetingsService.removeParticipants(meetingId, participantEmails, userEmail);
            return ResponseEntity.ok("Participant has been removed successfully");
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @Transactional
    @DeleteMapping("/{meetingId}/deleteMeeting")
    public ResponseEntity<?> deleteMeeting(
            @PathVariable String meetingId,
            HttpServletRequest request) {
        try {
            User currentUser = jwtTokenUtil.getCurrentUser(request);
            String userEmail = currentUser.getEmail();
            upcomingMeetingsService.deleteMeeting(meetingId, userEmail);
            return ResponseEntity.ok("Meeting has been deleted successfully");
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
}




//package startup.backend.meetinglanding.controller;
//
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.transaction.Transactional;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import startup.backend.meetinglanding.dto.UpcomingMeetingsDto;
//import startup.backend.meetinglanding.entity.MeetingParticipants;
//import startup.backend.meetinglanding.entity.NewMeeting;
//import startup.backend.meetinglanding.entity.User;
//import startup.backend.meetinglanding.service.UpcomingMeetingsService;
//import startup.backend.meetinglanding.util.JwtTokenUtil;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/upcomingMeetings")
//public class UpcomingMeetingsController {
//
//    @Autowired
//    private  UpcomingMeetingsService upcomingMeetingsService;
//    @Autowired
//    private JwtTokenUtil jwtTokenUtil;
//
//    @GetMapping("/upcoming")
//    public ResponseEntity<List<UpcomingMeetingsDto>> getUpcomingMeetings() {
//        return ResponseEntity.ok(upcomingMeetingsService.getUpcomingMeetings());
//    }
//    @GetMapping("/calendar")
//    public ResponseEntity<List<UpcomingMeetingsDto>> getCalendarMeetings() {
//        return ResponseEntity.ok(upcomingMeetingsService.getCalendarMeetings());
//    }
//    @PutMapping("/{meetingId}/update")
//    public ResponseEntity<?> updateMeeting(
//            @PathVariable String meetingId,
//            @RequestBody NewMeeting updateMeeting,
//            HttpServletRequest request) {
//        try {
//            User currentUser = jwtTokenUtil.getCurrentUser(request);
//            String userEmail = currentUser.getEmail();
//            NewMeeting meeting = upcomingMeetingsService.updateMeeting(meetingId, updateMeeting, userEmail);
//            System.out.println("Meeting host email: " + meeting.getHostEmail());
//            return ResponseEntity.ok(meeting);
//        }
//        catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
//        }
//    }
//
//    @GetMapping("/{meetingId}/getParticipants")
//    public ResponseEntity<?> getParticipants(
//            @PathVariable String meetingId,
//            HttpServletRequest request) {
//        try {
//            User currentUser = jwtTokenUtil.getCurrentUser(request);
//            String userEmail = currentUser.getEmail();
//            List<MeetingParticipants> participants = upcomingMeetingsService.getParticipants(meetingId, userEmail);
//            return ResponseEntity.ok(participants);
//        }
//        catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
//        }
//    }
//
//    @PostMapping("/{meetingId}/addParticipants")
//    public ResponseEntity<?> addParticipants(
//            @PathVariable String meetingId,
//            @RequestParam List<String> participantEmails,
//            HttpServletRequest request) {
//        try {
//            User currentUser = jwtTokenUtil.getCurrentUser(request);
//            String userEmail = currentUser.getEmail();
//            List<MeetingParticipants> participant = upcomingMeetingsService.addParticipants(meetingId, participantEmails, userEmail);
//            return ResponseEntity.ok(participant);
//        }
//        catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
//        }
//    }
//
//    @Transactional
//    @DeleteMapping("/{meetingId}/removeParticipants")
//    public ResponseEntity<?> removeParticipants(
//            @PathVariable String meetingId,
//            @RequestParam List<String> participantEmails,
//            HttpServletRequest request) {
//        try {
//            User currentUser = jwtTokenUtil.getCurrentUser(request);
//            String userEmail = currentUser.getEmail();
//            upcomingMeetingsService.removeParticipants(meetingId, participantEmails, userEmail);
//            return ResponseEntity.ok("Participant has been removed successfully");
//        }
//        catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
//        }
//    }
//
//    @Transactional
//    @DeleteMapping("/{meetingId}/deleteMeeting")
//    public ResponseEntity<?> deleteMeeting(
//            @PathVariable String meetingId,
//            HttpServletRequest request) {
//        try {
//            User currentUser = jwtTokenUtil.getCurrentUser(request);
//            String userEmail = currentUser.getEmail();
//            upcomingMeetingsService.deleteMeeting(meetingId, userEmail);
//            return ResponseEntity.ok("Meeting has been deleted successfully");
//        }
//        catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
//        }
//    }
//}