package startup.backend.meetinglanding.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import startup.backend.meetinglanding.dto.ChatMessageDto;
import startup.backend.meetinglanding.dto.MeetingAttendanceDto;
import startup.backend.meetinglanding.dto.MeetingParticipantsResponse;
import startup.backend.meetinglanding.dto.MeetingRoomPersonResponse;
import startup.backend.meetinglanding.entity.*;
import startup.backend.meetinglanding.repository.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetingRoomServiceImpl implements MeetingRoomService {

    private final MeetingRoomRepository meetingRoomRepository;
    private final UserRepository userRepository;
    private final NewMeetingRepository newMeetingRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final ChatMessageRepository chatMessageRepository;
    private final MeetingParticipantsRepository meetingParticipantsRepository;

    public MeetingAttendance joinMeetingRoom(String meetingId, String userEmail) {
        var existingAttendance = meetingRoomRepository.findByMeetingIdAndUserEmailAndActiveTrue(meetingId, userEmail);
        if (existingAttendance.isPresent()) {
            return existingAttendance.get();
        }
        MeetingAttendance attendance = new MeetingAttendance();
        attendance.setMeetingId(meetingId);
        attendance.setUserEmail(userEmail);
        attendance.setJoinedAt(LocalDateTime.now());
        attendance.setLeftAt(null);
        attendance.setActive(true);
        MeetingAttendance savedAttendance = meetingRoomRepository.save(attendance);
        broadcastPeopleUpdate(meetingId);
        return savedAttendance;
    }

    public MeetingAttendance leaveMeetingRoom(String meetingId, String userEmail) {
        var existingAttendance = meetingRoomRepository.findByMeetingIdAndUserEmailAndActiveTrue(meetingId, userEmail);
        if (existingAttendance.isEmpty()) {
            throw new RuntimeException("User is not currently in the meeting");
        }
        MeetingAttendance attendance = existingAttendance.get();
        attendance.setLeftAt(LocalDateTime.now());
        attendance.setActive(false);
        MeetingAttendance savedAttendance = meetingRoomRepository.save(attendance);
        broadcastPeopleUpdate(meetingId);
        return savedAttendance;
    }

    @Override
    public List<MeetingRoomPersonResponse> getActiveParticipants(String meetingId) {

        List<MeetingAttendance> attendances = meetingRoomRepository.findByMeetingIdAndActiveTrue(meetingId);
        NewMeeting meetingDetails = newMeetingRepository.findByMeetingId(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

        String hostEmail = meetingDetails.getHostEmail();
        List<MeetingRoomPersonResponse> people = new ArrayList<>();

        for (MeetingAttendance attendance : attendances) {
            User user = userRepository.findByEmail(attendance.getUserEmail())
                    .orElseThrow(() -> new RuntimeException("User not found: " + attendance.getUserEmail()));
            String name = user.getFirstName() + " " + user.getLastName();
            String role;
            if (attendance.getUserEmail().equalsIgnoreCase(hostEmail)) {
                role = "HOST";
            } else {
                role = "PARTICIPANT";
            }
            people.add(new MeetingRoomPersonResponse(name, role));
        }
        return people;
    }

    @Override
    public MeetingParticipantsResponse getMeetingParticipants(String meetingId) {

        List<MeetingParticipants> scheduledParticipants = meetingParticipantsRepository.findByMeetingId(meetingId);
        List<MeetingAttendance> activeAttendances = meetingRoomRepository.findByMeetingIdAndActiveTrue(meetingId);
        NewMeeting meetingDetails = newMeetingRepository.findByMeetingId(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

        String hostEmail = meetingDetails.getHostEmail();
        Set<String> activeEmails = activeAttendances.stream()
                .map(MeetingAttendance::getUserEmail)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        List<MeetingRoomPersonResponse> joined = new ArrayList<>();
        List<MeetingRoomPersonResponse> notJoined = new ArrayList<>();

        for (MeetingParticipants participant : scheduledParticipants) {
            String email = participant.getEmail();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found: " + email));
            String name = user.getFirstName() + " " + user.getLastName();
            String role;
            if (email.equalsIgnoreCase(hostEmail)) {
                role = "HOST";
            }
            else {
                role = "PARTICIPANT";
            }
            MeetingRoomPersonResponse person = new MeetingRoomPersonResponse(name, role);
            if (activeEmails.contains(email.toLowerCase())) {
                joined.add(person);
            } else {
                notJoined.add(person);
            }
        }
        return new MeetingParticipantsResponse(joined, notJoined);
    }

    @Override
    public ChatMessage saveMessage(String meetingId, String senderEmail, String message) {
        ChatMessage chatMessage = new ChatMessage();

        chatMessage.setMeetingId(meetingId);
        chatMessage.setSenderEmail(senderEmail);
        chatMessage.setMessage(message);
        chatMessage.setSentAt(java.time.LocalDateTime.now());

        return chatMessageRepository.save(chatMessage);
    }

    @Override
    public List<ChatMessageDto> getChatHistory(String meetingId) {
        List<ChatMessage> messages = chatMessageRepository.findByMeetingIdOrderBySentAtAsc(meetingId);
        List<ChatMessageDto> chatHistory = new ArrayList<>();
        for (ChatMessage message : messages) {
            User user = userRepository.findByEmail(message.getSenderEmail())
                    .orElseThrow(() -> new RuntimeException("User not found: " + message.getSenderEmail()));
            String senderName = user.getFirstName() + " " + user.getLastName();
            ChatMessageDto dto = new ChatMessageDto(senderName, message.getMessage(), message.getSentAt().toString());
            chatHistory.add(dto);
        }
        return chatHistory;
    }

    @Override
    public List<MeetingAttendanceDto> getAttendance(String meetingId) {
        List<MeetingAttendance> attendances = meetingRoomRepository.findByMeetingId(meetingId);
        List<MeetingAttendanceDto> attendanceList = new ArrayList<>();
        for (MeetingAttendance attendance : attendances) {
            User user = userRepository.findByEmail(attendance.getUserEmail())
                    .orElseThrow(() -> new RuntimeException("User not found: " + attendance.getUserEmail()));
            String name = user.getFirstName() + " " + user.getLastName();
            Long durationMinutes = null;
            if (attendance.getJoinedAt() != null) {
                LocalDateTime endTime = attendance.getLeftAt() != null
                        ? attendance.getLeftAt()
                        : LocalDateTime.now();
                durationMinutes = java.time.Duration.between(attendance.getJoinedAt(), endTime).toMinutes();
            }
            MeetingAttendanceDto dto = new MeetingAttendanceDto();
            dto.setName(name);
            dto.setEmail(attendance.getUserEmail());
            dto.setJoinedAt(attendance.getJoinedAt());
            dto.setLeftAt(attendance.getLeftAt());
            dto.setDurationMinutes(durationMinutes);
            attendanceList.add(dto);
        }
        return attendanceList;
    }

    public void broadcastPeopleUpdate(String meetingId) {
        List<MeetingRoomPersonResponse> people =getActiveParticipants(meetingId);
        simpMessagingTemplate.convertAndSend("/topic/meeting/" + meetingId + "/people", people);
    }
}