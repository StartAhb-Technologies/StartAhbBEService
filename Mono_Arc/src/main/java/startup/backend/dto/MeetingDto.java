package startup.backend.dto;

import lombok.*;
import startup.backend.entity.Meeting;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingDto {
    private Long id;
    private String meetingId;
    private String meetingCode;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long hostId;
    private String hostName;
    private List<Long> coHostIds;
    private List<Long> participantIds;
    private Boolean locked;
    private Boolean started;
    private Boolean lobbyEnabled;
    private Boolean recordingEnabled;
    private String password;
    private String joinUrl;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private Meeting.MeetingType type;
    private Meeting.MeetingStatus status;
    private List<ParticipantDto> participants;
}