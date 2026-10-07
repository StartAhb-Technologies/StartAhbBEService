package com.example.startahb_chat_service.controller;

import com.example.startahb_chat_service.entity.Meeting;
import com.example.startahb_chat_service.service.MeetingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/meetings")
//@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class MeetingController {

    private final MeetingService meetingService;

    // Browser link click support (GET) - Returns styled HTML response for Gmail button click
    @GetMapping(value = "/accept/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String acceptMeetingHtml(
            @PathVariable String id,
            @RequestParam(value = "participantEmail", required = false) String participantEmail,
            @RequestParam(value = "hostEmail", required = false) String hostEmail,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "duration", required = false) String duration) {
        Meeting meeting = meetingService.acceptMeeting(id, participantEmail, hostEmail, title, date, startTime, endTime, duration);
        return buildResponseHtml("Meeting Accepted",
                "You have successfully accepted the meeting request: <strong>"
                        + (meeting.getTitle() != null ? meeting.getTitle() : "Meeting") + "</strong>.",
                "#28a745");
    }


    // JSON API support (GET)
    @GetMapping(value = "/accept/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Meeting> acceptMeetingJson(
            @PathVariable String id,
            @RequestParam(value = "participantEmail", required = false) String participantEmail,
            @RequestParam(value = "hostEmail", required = false) String hostEmail,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "duration", required = false) String duration) {
        Meeting meeting = meetingService.acceptMeeting(id, participantEmail, hostEmail, title, date, startTime, endTime, duration);
        return ResponseEntity.ok(meeting);
    }


    // POST API support
    @PostMapping("/accept/{id}")
    public ResponseEntity<Meeting> acceptMeetingPost(
            @PathVariable String id,
            @RequestParam(value = "participantEmail", required = false) String participantEmail,
            @RequestParam(value = "hostEmail", required = false) String hostEmail,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "duration", required = false) String duration) {
        Meeting meeting = meetingService.acceptMeeting(id, participantEmail, hostEmail, title, date, startTime, endTime, duration);
        return ResponseEntity.ok(meeting);
    }


    // Browser link click support (GET) - Returns styled HTML response for Gmail button click
    @GetMapping(value = "/decline/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String declineMeetingHtml(
            @PathVariable String id,
            @RequestParam(value = "participantEmail", required = false) String participantEmail,
            @RequestParam(value = "hostEmail", required = false) String hostEmail,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "duration", required = false) String duration) {
        Meeting meeting = meetingService.declineMeeting(id, participantEmail, hostEmail, title, date, startTime, endTime, duration);
        return buildResponseHtml("Meeting Declined",
                "You have declined the meeting request: <strong>"
                        + (meeting.getTitle() != null ? meeting.getTitle() : "Meeting") + "</strong>.",
                "#dc3545");
    }


    // JSON API support (GET)
    @GetMapping(value = "/decline/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Meeting> declineMeetingJson(
            @PathVariable String id,
            @RequestParam(value = "participantEmail", required = false) String participantEmail,
            @RequestParam(value = "hostEmail", required = false) String hostEmail,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "duration", required = false) String duration) {
        Meeting meeting = meetingService.declineMeeting(id, participantEmail, hostEmail, title, date, startTime, endTime, duration);
        return ResponseEntity.ok(meeting);
    }


    // POST API support
    @PostMapping("/decline/{id}")
    public ResponseEntity<Meeting> declineMeetingPost(
            @PathVariable String id,
            @RequestParam(value = "participantEmail", required = false) String participantEmail,
            @RequestParam(value = "hostEmail", required = false) String hostEmail,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "date", required = false) String date,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime,
            @RequestParam(value = "duration", required = false) String duration) {
        Meeting meeting = meetingService.declineMeeting(id, participantEmail, hostEmail, title, date, startTime, endTime, duration);
        return ResponseEntity.ok(meeting);
    }

    @PostMapping
    public ResponseEntity<Meeting> createMeeting(@RequestBody Meeting meeting) {
        Meeting created = meetingService.createMeeting(meeting);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Meeting> getMeeting(@PathVariable String id) {
        return ResponseEntity.ok(meetingService.getMeetingById(id));
    }

    @GetMapping
    public ResponseEntity<List<Meeting>> getAllMeetings() {
        return ResponseEntity.ok(meetingService.getAllMeetings());
    }

    private String buildResponseHtml(String title, String message, String themeColor) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "    <meta charset=\"UTF-8\">" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
                "    <title>" + title + "</title>" +
                "    <style>" +
                "        body { font-family: 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; background-color: #f4f7f6; margin: 0; display: flex; justify-content: center; align-items: center; height: 100vh; }" +
                "        .card { background: #ffffff; padding: 40px; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.08); text-align: center; max-width: 420px; width: 90%; }" +
                "        .icon-circle { width: 70px; height: 70px; border-radius: 50%; background-color: " + themeColor + "; color: white; font-size: 36px; display: flex; align-items: center; justify-content: center; margin: 0 auto 20px auto; }" +
                "        h2 { color: #333; margin-bottom: 12px; font-size: 24px; }" +
                "        p { color: #666; font-size: 16px; line-height: 1.5; margin-bottom: 24px; }" +
                "        .badge { display: inline-block; padding: 6px 16px; border-radius: 20px; font-weight: bold; background: " + themeColor + "22; color: " + themeColor + "; text-transform: uppercase; font-size: 13px; font-weight: 600; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class=\"card\">" +
                "        <div class=\"icon-circle\">" + (themeColor.equals("#28a745") ? "&#10004;" : "&#10008;") + "</div>" +
                "        <h2>" + title + "</h2>" +
                "        <p>" + message + "</p>" +
                "        <div class=\"badge\">Status Updated</div>" +
                "    </div>" +
                "</body>" +
                "</html>";
    }

    // Get meetings for the currently logged-in participant
    @GetMapping("/my-meetings")
    public ResponseEntity<List<Meeting>> getMyMeetings() {
        List<Meeting> meetings = meetingService.getMeetingsForLoggedInUser();
        return ResponseEntity.ok(meetings);
    }
}