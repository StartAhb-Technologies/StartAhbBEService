package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import startup.backend.dto.*;
import startup.backend.entity.*;
import startup.backend.repository.*;
import startup.backend.feignClient.AuthServiceClient;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetingService {
    
    private final MeetingRepository meetingRepository;
    private final MeetingParticipantRepository participantRepository;
    private final AuthServiceClient authServiceClient;
    private final SimpMessagingTemplate messagingTemplate;
    public MeetingDto createMeeting(MeetingDto dto) {
        // Validate required fields
        if (dto.getHostId() == null) {
            throw new RuntimeException("Host ID is required");
        }

        String meetingId = dto.getType() == Meeting.MeetingType.INSTANT
                ? generateMeetingCode()
                : generateUniqueId();

        Meeting meeting = Meeting.builder()
                .meetingId(meetingId)
                .meetingCode(generate12DigitCode())
                .title(dto.getTitle() != null ? dto.getTitle() : "Untitled Meeting")
                .description(dto.getDescription())
                .startTime(dto.getStartTime() != null ? dto.getStartTime() : LocalDateTime.now())
                .endTime(dto.getEndTime())
                .hostId(dto.getHostId())
                .coHostIds("")
                .participantIds("")
                .locked(false)
                .started(false)
                .type(dto.getType() != null ? dto.getType() : Meeting.MeetingType.INSTANT)
                .status(Meeting.MeetingStatus.SCHEDULED)
                .password(dto.getPassword())
                .lobbyEnabled(dto.getLobbyEnabled() != null ? dto.getLobbyEnabled() : true)
                .recordingEnabled(dto.getRecordingEnabled() != null ? dto.getRecordingEnabled() : false)
                .maxParticipants(dto.getMaxParticipants() != null ? dto.getMaxParticipants() : 100)
                .lastUsedAt(LocalDateTime.now())
                .build();

        meeting = meetingRepository.save(meeting);

        // ✅ Automatically add the host as a participant (if not already)
        MeetingParticipant hostParticipant = MeetingParticipant.builder()
                .meeting(meeting)
                .userId(dto.getHostId())
                .username(fetchUsername(dto.getHostId())) // helper below
                .role(MeetingParticipant.ParticipantRole.HOST)
                .status(MeetingParticipant.ParticipantStatus.JOINED)
                .joinTime(LocalDateTime.now())
                .audioMuted(false)
                .videoOff(false)
                .handRaised(false)
                .screenSharing(false)
                .inWaitingRoom(false)
                .build();

        participantRepository.save(hostParticipant);

        // Add any invited participants if provided
        if (dto.getParticipantIds() != null) {
            addParticipants(meeting.getId(), dto.getParticipantIds());
        }

        // Optional: mark meeting started if it's INSTANT
        if (meeting.getType() == Meeting.MeetingType.INSTANT) {
            meeting.setStarted(true);
            meeting.setStatus(Meeting.MeetingStatus.ACTIVE);
            meetingRepository.save(meeting);
        }

        return toDto(meeting);
    }

    /**
     * Helper method to safely get username from AuthService or fallback.
     */
    private String fetchUsername(Long userId) {
        try {
            var userResponse = authServiceClient.getUserById(userId);
            Map<String, Object> data = userResponse.getBody().getData();
            return data.get("firstName") + " " + data.get("lastName");
        } catch (Exception e) {
            return "User " + userId;
        }
    }

//    public MeetingDto createMeeting(MeetingDto dto) {
//        // Validate required fields
//        if (dto.getHostId() == null) {
//            throw new RuntimeException("Host ID is required");
//        }
//
//        String meetingId = dto.getType() == Meeting.MeetingType.INSTANT ?
//            generateMeetingCode() : generateUniqueId();
//
//        Meeting meeting = Meeting.builder()
//            .meetingId(meetingId)
//            .meetingCode(generate12DigitCode())
//            .title(dto.getTitle() != null ? dto.getTitle() : "Untitled Meeting")
//            .description(dto.getDescription())
//            .startTime(dto.getStartTime() != null ? dto.getStartTime() : LocalDateTime.now())
//            .endTime(dto.getEndTime())
//            .hostId(dto.getHostId())
//            .coHostIds("")
//            .participantIds("")
//            .locked(false)
//            .started(false)
//            .type(dto.getType() != null ? dto.getType() : Meeting.MeetingType.INSTANT)
//            .status(Meeting.MeetingStatus.SCHEDULED)
//            .password(dto.getPassword())
//            .lobbyEnabled(dto.getLobbyEnabled() != null ? dto.getLobbyEnabled() : true)
//            .recordingEnabled(dto.getRecordingEnabled() != null ? dto.getRecordingEnabled() : false)
//            .maxParticipants(dto.getMaxParticipants() != null ? dto.getMaxParticipants() : 100)
//            .lastUsedAt(LocalDateTime.now())
//            .build();
//
//        meeting = meetingRepository.save(meeting);
//
//        // Add participants
//        if (dto.getParticipantIds() != null) {
//            addParticipants(meeting.getId(), dto.getParticipantIds());
//        }
//
//        return toDto(meeting);
//    }
    
    public MeetingDto joinMeetingByIdOrCode(String identifier, Long userId, String password) {
        Optional<Meeting> meetingOpt = meetingRepository.findByMeetingId(identifier);
        if (meetingOpt.isEmpty()) {
            meetingOpt = meetingRepository.findByMeetingCode(identifier);
        }
        if (meetingOpt.isEmpty()) {
            throw new RuntimeException("Meeting not found");
        }
        Meeting meeting = meetingOpt.get();
        
        meeting.setLastUsedAt(LocalDateTime.now());
        meetingRepository.save(meeting);
        
        if (meeting.getPassword() != null && !meeting.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }
        
        MeetingParticipant participant = participantRepository
            .findByMeetingIdAndUserId(meeting.getId(), userId)
            .orElse(createParticipant(meeting, userId));
        
        if (meeting.getLobbyEnabled() && !isHostOrCoHost(meeting, userId)) {
            participant.setInWaitingRoom(true);
            participant.setStatus(MeetingParticipant.ParticipantStatus.WAITING);
        } else {
            participant.setStatus(MeetingParticipant.ParticipantStatus.JOINED);
            participant.setJoinTime(LocalDateTime.now());
            
            if (!meeting.getStarted()) {
                meeting.setStarted(true);
                meeting.setStatus(Meeting.MeetingStatus.ACTIVE);
                meetingRepository.save(meeting);
            }
        }
        
        participantRepository.save(participant);
        
        // Notify other participants
        notifyParticipantUpdate(meeting.getMeetingId(), "PARTICIPANT_JOINED", participant);
        
        return toDto(meeting);
    }
    
    public MeetingDto joinMeeting(String meetingId, Long userId, String password) {
        return joinMeetingByIdOrCode(meetingId, userId, password);
    }
    
    public void admitParticipant(String meetingId, Long participantId, Long hostId) {
        Meeting meeting = meetingRepository.findByMeetingId(meetingId)
            .orElseThrow(() -> new RuntimeException("Meeting not found"));
        
        if (!isHostOrCoHost(meeting, hostId)) {
            throw new RuntimeException("Only host or co-host can admit participants");
        }
        
        MeetingParticipant participant = participantRepository
            .findByMeetingIdAndUserId(meeting.getId(), participantId)
            .orElseThrow(() -> new RuntimeException("Participant not found"));
        
        participant.setInWaitingRoom(false);
        participant.setStatus(MeetingParticipant.ParticipantStatus.JOINED);
        participant.setJoinTime(LocalDateTime.now());
        participantRepository.save(participant);
        
        notifyParticipantUpdate(meetingId, "PARTICIPANT_ADMITTED", participant);
    }
    
    public void updateParticipantStatus(String meetingId, Long userId, String action, Object data) {
        Meeting meeting = meetingRepository.findByMeetingId(meetingId)
            .orElseThrow(() -> new RuntimeException("Meeting not found"));
        
        MeetingParticipant participant = participantRepository
            .findByMeetingIdAndUserId(meeting.getId(), userId)
            .orElseThrow(() -> new RuntimeException("Participant not found"));
        
        switch (action) {
            case "MUTE_AUDIO" -> participant.setAudioMuted(true);
            case "UNMUTE_AUDIO" -> participant.setAudioMuted(false);
            case "TURN_OFF_VIDEO" -> participant.setVideoOff(true);
            case "TURN_ON_VIDEO" -> participant.setVideoOff(false);
            case "RAISE_HAND" -> participant.setHandRaised(true);
            case "LOWER_HAND" -> participant.setHandRaised(false);
            case "START_SCREEN_SHARE" -> participant.setScreenSharing(true);
            case "STOP_SCREEN_SHARE" -> participant.setScreenSharing(false);
        }
        
        participantRepository.save(participant);
        notifyParticipantUpdate(meetingId, action, participant);
    }
    
    public void promoteToCoHost(String meetingId, Long participantId, Long hostId) {
        Meeting meeting = meetingRepository.findByMeetingId(meetingId)
            .orElseThrow(() -> new RuntimeException("Meeting not found"));
        
        if (!meeting.getHostId().equals(hostId)) {
            throw new RuntimeException("Only host can promote participants");
        }
        
        MeetingParticipant participant = participantRepository
            .findByMeetingIdAndUserId(meeting.getId(), participantId)
            .orElseThrow(() -> new RuntimeException("Participant not found"));
        
        participant.setRole(MeetingParticipant.ParticipantRole.CO_HOST);
        participantRepository.save(participant);
        
        notifyParticipantUpdate(meetingId, "PROMOTED_TO_COHOST", participant);
    }
    
    public void endMeeting(String meetingId, Long hostId) {
        Meeting meeting = meetingRepository.findByMeetingId(meetingId)
            .orElseThrow(() -> new RuntimeException("Meeting not found"));
        
        if (!meeting.getHostId().equals(hostId)) {
            throw new RuntimeException("Only host can end meeting");
        }
        
        meeting.setStatus(Meeting.MeetingStatus.ENDED);
        meeting.setEndTime(LocalDateTime.now());
        meetingRepository.save(meeting);
        
        // Notify all participants
        messagingTemplate.convertAndSend("/topic/meeting/" + meetingId, 
            Map.of("type", "MEETING_ENDED", "timestamp", System.currentTimeMillis()));
    }
    
    private void addParticipants(Long meetingId, List<Long> participantIds) {
        Meeting meeting = meetingRepository.findById(meetingId)
            .orElseThrow(() -> new RuntimeException("Meeting not found"));
        
        for (Long userId : participantIds) {
            // Skip if participant already exists
            if (!participantRepository.findByMeetingIdAndUserId(meetingId, userId).isPresent()) {
                createParticipant(meeting, userId);
            }
        }
    }
    
    private MeetingParticipant createParticipant(Meeting meeting, Long userId) {
        try {
            var userResponse = authServiceClient.getUserById(userId);
            Map<String, Object> userData = userResponse.getBody().getData();
            String username = userData.get("firstName") + " " + userData.get("lastName");
            
            MeetingParticipant participant = MeetingParticipant.builder()
                .meeting(meeting)
                .userId(userId)
                .username(username)
                .role(meeting.getHostId().equals(userId) ? 
                    MeetingParticipant.ParticipantRole.HOST : MeetingParticipant.ParticipantRole.PARTICIPANT)
                .status(MeetingParticipant.ParticipantStatus.INVITED)
                .build();
            
            return participantRepository.save(participant);
        } catch (Exception e) {
            // Fallback if user service is unavailable
            MeetingParticipant participant = MeetingParticipant.builder()
                .meeting(meeting)
                .userId(userId)
                .username("User " + userId)
                .role(meeting.getHostId().equals(userId) ? 
                    MeetingParticipant.ParticipantRole.HOST : MeetingParticipant.ParticipantRole.PARTICIPANT)
                .status(MeetingParticipant.ParticipantStatus.INVITED)
                .build();
            
            return participantRepository.save(participant);
        }
    }
    
    private boolean isHostOrCoHost(Meeting meeting, Long userId) {
        if (meeting.getHostId().equals(userId)) return true;
        
        return participantRepository.findByMeetingIdAndUserId(meeting.getId(), userId)
            .map(p -> p.getRole() == MeetingParticipant.ParticipantRole.CO_HOST)
            .orElse(false);
    }
    
    private void notifyParticipantUpdate(String meetingId, String action, MeetingParticipant participant) {
        ParticipantActionDto update = ParticipantActionDto.builder()
            .meetingId(meetingId)
            .userId(participant.getUserId())
            .action(action)
            .timestamp(System.currentTimeMillis())
            .build();
        
        messagingTemplate.convertAndSend("/topic/meeting/" + meetingId + "/participants", update);
    }
    
    private String generateMeetingCode() {
        String code;
        do {
            code = String.format("%03d-%03d-%03d", 
                new Random().nextInt(1000), 
                new Random().nextInt(1000), 
                new Random().nextInt(1000));
        } while (meetingRepository.findByMeetingId(code).isPresent());
        return code;
    }
    
    private String generate12DigitCode() {
        String code;
        Random random = new Random();
        do {
            code = String.format("%012d", Math.abs(random.nextLong() % 1000000000000L));
        } while (meetingRepository.findByMeetingCode(code).isPresent());
        return code;
    }
    
    private String generateUniqueId() {
        String id;
        do {
            id = UUID.randomUUID().toString().substring(0, 8);
        } while (meetingRepository.findByMeetingId(id).isPresent());
        return id;
    }
    
    public List<MeetingDto> getUpcomingMeetings(Long userId) {
        return meetingRepository.findUpcomingByUser(userId, LocalDateTime.now())
            .stream().map(this::toDto).collect(Collectors.toList());
    }
    
    public List<MeetingDto> getPastMeetings(Long userId) {
        return meetingRepository.findPastByUser(userId, LocalDateTime.now())
            .stream().map(this::toDto).collect(Collectors.toList());
    }
    
    public MeetingDto updateMeeting(Long id, MeetingDto dto) {
        Meeting meeting = meetingRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Meeting not found"));
        
        meeting.setTitle(dto.getTitle());
        meeting.setDescription(dto.getDescription());
        meeting.setStartTime(dto.getStartTime());
        meeting.setEndTime(dto.getEndTime());
        
        meeting = meetingRepository.save(meeting);
        return toDto(meeting);
    }
    
    public void deleteMeeting(Long id) {
        meetingRepository.deleteById(id);
    }
    
    public void lockMeeting(String meetingId) {
        Meeting meeting = meetingRepository.findByMeetingId(meetingId)
            .orElseThrow(() -> new RuntimeException("Meeting not found"));
        meeting.setLocked(true);
        meetingRepository.save(meeting);
    }
    
    public void kickUser(String meetingId, Long userId) {
        Meeting meeting = meetingRepository.findByMeetingId(meetingId)
            .orElseThrow(() -> new RuntimeException("Meeting not found"));
        
        MeetingParticipant participant = participantRepository
            .findByMeetingIdAndUserId(meeting.getId(), userId)
            .orElseThrow(() -> new RuntimeException("Participant not found"));
        
        participant.setStatus(MeetingParticipant.ParticipantStatus.REMOVED);
        participant.setLeaveTime(LocalDateTime.now());
        participantRepository.save(participant);
        
        notifyParticipantUpdate(meetingId, "PARTICIPANT_REMOVED", participant);
    }
    
    public List<ParticipantDto> getParticipants(String meetingId) {
        Meeting meeting = meetingRepository.findByMeetingId(meetingId)
            .orElseThrow(() -> new RuntimeException("Meeting not found"));
        
        return participantRepository.findByMeetingId(meeting.getId())
            .stream().map(this::toParticipantDto).collect(Collectors.toList());
    }
    
    private MeetingDto toDto(Meeting meeting) {
        List<MeetingParticipant> participants = participantRepository.findByMeetingId(meeting.getId());
        
        return MeetingDto.builder()
            .id(meeting.getId())
            .meetingId(meeting.getMeetingId())
            .meetingCode(meeting.getMeetingCode())
            .title(meeting.getTitle())
            .description(meeting.getDescription())
            .startTime(meeting.getStartTime())
            .endTime(meeting.getEndTime())
            .hostId(meeting.getHostId())
            .locked(meeting.getLocked())
            .started(meeting.getStarted())
            .lobbyEnabled(meeting.getLobbyEnabled())
            .recordingEnabled(meeting.getRecordingEnabled())
            .password(meeting.getPassword())
            .maxParticipants(meeting.getMaxParticipants())
            .type(meeting.getType())
            .status(meeting.getStatus())
            .joinUrl("http://localhost:4200/meeting/" + meeting.getMeetingId())
            .currentParticipants((int) participants.stream()
                .filter(p -> p.getStatus() == MeetingParticipant.ParticipantStatus.JOINED).count())
            .participants(participants.stream().map(this::toParticipantDto).collect(Collectors.toList()))
            .build();
    }
    
    private ParticipantDto toParticipantDto(MeetingParticipant participant) {
        return ParticipantDto.builder()
            .userId(participant.getUserId())
            .username(participant.getUsername())
            .role(participant.getRole().name())
            .status(participant.getStatus().name())
            .audioMuted(participant.getAudioMuted())
            .videoOff(participant.getVideoOff())
            .handRaised(participant.getHandRaised())
            .screenSharing(participant.getScreenSharing())
            .inWaitingRoom(participant.getInWaitingRoom())
            .joinTime(participant.getJoinTime())
            .build();
    }
}