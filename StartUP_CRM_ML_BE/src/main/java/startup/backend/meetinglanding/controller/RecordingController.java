package startup.backend.meetinglanding.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import startup.backend.meetinglanding.dto.RecordingPermissionResponse;
import startup.backend.meetinglanding.dto.RecordingResponse;
import startup.backend.meetinglanding.dto.ShareRecordingRequest;
import startup.backend.meetinglanding.entity.MeetingRecording;
import startup.backend.meetinglanding.entity.User;
import startup.backend.meetinglanding.service.RecordingService;
import startup.backend.meetinglanding.util.JwtTokenUtil;

import java.util.List;

@RestController
@RequestMapping("/api/recordings")
@RequiredArgsConstructor
public class RecordingController {

    private final RecordingService recordingService;
    private final JwtTokenUtil jwtTokenUtil;

    @GetMapping("/{meetingId}/permission")
    public ResponseEntity<RecordingPermissionResponse> getRecordingPermission(
            @PathVariable String meetingId,
            HttpServletRequest request) {

        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();
        RecordingPermissionResponse response = recordingService.getRecordingPermission(meetingId, userEmail);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{meetingId}/start")
    public ResponseEntity<MeetingRecording> startRecording(@PathVariable String meetingId, HttpServletRequest request) {
        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();
        MeetingRecording recording = recordingService.startRecording(meetingId, userEmail);
        return ResponseEntity.ok(recording);
    }

    @PostMapping("/{recordingId}/stop")
    public ResponseEntity<MeetingRecording> stopRecording(@PathVariable Long recordingId, HttpServletRequest request) {
        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();
        MeetingRecording recording = recordingService.stopRecording(recordingId, userEmail);
        return ResponseEntity.ok(recording);
    }

    @GetMapping("/host")
    public ResponseEntity<List<RecordingResponse>> getHostRecordings(HttpServletRequest request) {
        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();
        List<RecordingResponse> recordings = recordingService.getHostRecordings(userEmail);
        return ResponseEntity.ok(recordings);
    }

    @PostMapping("/{recordingId}/upload")
    public ResponseEntity<MeetingRecording> uploadRecording(
            @PathVariable Long recordingId,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {

        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();
        MeetingRecording recording = recordingService.uploadRecording(recordingId, userEmail, file);
        return ResponseEntity.ok(recording);
    }

    @GetMapping("/{recordingId}/file")
    public ResponseEntity<Resource> getRecordingFile(@PathVariable Long recordingId, HttpServletRequest request) {
        User currentUser = jwtTokenUtil.getCurrentUser(request);
        String userEmail = currentUser.getEmail();
        Resource resource = recordingService.getRecordingFile(recordingId, userEmail);
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + resource.getFilename() + "\""
                ).body(resource);
    }

    @PostMapping("/{recordingId}/share")
    public ResponseEntity<String> shareRecording(
            @PathVariable Long recordingId,
            @RequestBody ShareRecordingRequest request,
            HttpServletRequest httpRequest) {

        User currentUser = jwtTokenUtil.getCurrentUser(httpRequest);
        String hostEmail = currentUser.getEmail();
        recordingService.shareRecording(recordingId, hostEmail, request.getRecipientEmails());
        return ResponseEntity.ok("Recording shared successfully");
    }
}