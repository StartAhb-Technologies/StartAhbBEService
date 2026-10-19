package startup.backend.meetinglanding.dto;

import java.time.LocalDateTime;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeetingDto {
    private Long id;
    private String meetingId;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long hostId;
    private Set<Long> participantIds;
    private boolean locked;
    private boolean started;
    private boolean lobbyEnabled;
}