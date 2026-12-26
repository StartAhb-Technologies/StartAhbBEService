package startup.backend.meetinglanding.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MeetingAttendanceDto {
    private String name;
    private String email;
    private LocalDateTime joinedAt;
    private LocalDateTime leftAt;
    private Long durationMinutes;
}
