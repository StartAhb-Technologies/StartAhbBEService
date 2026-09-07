package com.example.startahb_chat_service.service;

import com.example.startahb_chat_service.entity.Meeting;
import com.example.startahb_chat_service.enums.MeetingStatus;
import com.example.startahb_chat_service.exception.ResourceNotFoundException;
import com.example.startahb_chat_service.feign.StartUpBeClient;
import com.example.startahb_chat_service.repository.MeetingRepository;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MeetingService {

    private final MeetingRepository meetingRepository;
    private final UserContextService userContextService;
    private final StartUpBeClient startUpBeClient; // <--- INJECT FEIGN CLIENT

    public Meeting createMeeting(Meeting meeting) {
        if (meeting.getId() == null || meeting.getId().trim().isEmpty()) {
            meeting.setId(UUID.randomUUID().toString());
        }
        if (meeting.getStatus() == null) {
            meeting.setStatus(MeetingStatus.PENDING);
        }
        meeting.setCreatedAt(LocalDateTime.now());
        meeting.setUpdatedAt(LocalDateTime.now());
        return meetingRepository.save(meeting);
    }
    public Meeting acceptMeeting(String id) {
        return acceptMeeting(id, null, null, null, null, null, null, null);
    }
    public Meeting acceptMeeting(String id, String participantEmail, String hostEmail, String title,
                                 String date, String startTime, String endTime, String duration) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseGet(() -> Meeting.builder()
                        .id(id)
                        .title(title != null && !title.trim().isEmpty() ? title : "Meeting Invitation")
                        .hostEmail(hostEmail)
                        .participantEmail(participantEmail)
                        .createdAt(LocalDateTime.now())
                        .build());
        meeting.setStatus(MeetingStatus.ACCEPTED);
        if (participantEmail != null && !participantEmail.trim().isEmpty()) meeting.setParticipantEmail(participantEmail);
        if (hostEmail != null && !hostEmail.trim().isEmpty()) meeting.setHostEmail(hostEmail);
        if (title != null && !title.trim().isEmpty()) meeting.setTitle(title);
        if (date != null && !date.trim().isEmpty()) meeting.setDate(date);
        if (startTime != null && !startTime.trim().isEmpty()) meeting.setStartTime(startTime);
        if (endTime != null && !endTime.trim().isEmpty()) meeting.setEndTime(endTime);
        if (duration != null && !duration.trim().isEmpty()) meeting.setDuration(duration);
        meeting.setUpdatedAt(LocalDateTime.now());
        Meeting saved = meetingRepository.save(meeting);
        // 🚀 Automatically notify StartUPBE_PAP via Feign!
        try {
            startUpBeClient.updateMeetingStatus(id, "ACCEPTED", participantEmail);
        } catch (Exception e) {
            System.err.println("Failed to notify StartUPBE_PAP via Feign: " + e.getMessage());
        }
        return saved;
    }


    public Meeting declineMeeting(String id) {
        return declineMeeting(id, null, null, null, null, null, null, null);
    }
    public Meeting declineMeeting(String id, String participantEmail, String hostEmail, String title,
                                  String date, String startTime, String endTime, String duration) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseGet(() -> Meeting.builder()
                        .id(id)
                        .title(title != null && !title.trim().isEmpty() ? title : "Meeting Invitation")
                        .hostEmail(hostEmail)
                        .participantEmail(participantEmail)
                        .createdAt(LocalDateTime.now())
                        .build());
        meeting.setStatus(MeetingStatus.DECLINED);
        if (participantEmail != null && !participantEmail.trim().isEmpty()) meeting.setParticipantEmail(participantEmail);
        if (hostEmail != null && !hostEmail.trim().isEmpty()) meeting.setHostEmail(hostEmail);
        if (title != null && !title.trim().isEmpty()) meeting.setTitle(title);
        if (date != null && !date.trim().isEmpty()) meeting.setDate(date);
        if (startTime != null && !startTime.trim().isEmpty()) meeting.setStartTime(startTime);
        if (endTime != null && !endTime.trim().isEmpty()) meeting.setEndTime(endTime);
        if (duration != null && !duration.trim().isEmpty()) meeting.setDuration(duration);
        meeting.setUpdatedAt(LocalDateTime.now());
        Meeting saved = meetingRepository.save(meeting);
        // 🚀 Automatically notify StartUPBE_PAP via Feign!
        try {
            startUpBeClient.updateMeetingStatus(id, "DECLINED", participantEmail);
        } catch (Exception e) {
            System.err.println("Failed to notify StartUPBE_PAP via Feign: " + e.getMessage());
        }
        return saved;
    }


    public Meeting getMeetingById(String id) {
        return meetingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meeting not found with ID: " + id));
    }

    public List<Meeting> getAllMeetings() {
        return meetingRepository.findAll();
    }
    public List<Meeting> getMeetingsForLoggedInUser() {
        String loggedInEmail = userContextService.getLoggedInUserEmail();
        if (loggedInEmail == null || loggedInEmail.isEmpty()) {
            throw new RuntimeException("No authenticated user found in token context.");
        }
        return meetingRepository.findByHostEmailOrParticipantEmail(loggedInEmail, loggedInEmail);
    }
}