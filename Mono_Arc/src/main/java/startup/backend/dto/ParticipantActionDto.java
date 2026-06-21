package startup.backend.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantActionDto {
    private String meetingId;
    private Long userId;
    private String action; // MUTE, UNMUTE, VIDEO_ON, VIDEO_OFF, RAISE_HAND, etc.
    private Object data;
    private Long timestamp;
}