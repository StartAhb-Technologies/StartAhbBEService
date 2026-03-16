package startup.backend.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantDto {
    private Long userId;
    private String username;
    private String role;
    private String status;
    private Boolean audioMuted;
    private Boolean videoOff;
    private Boolean handRaised;
    private Boolean screenSharing;
    private Boolean inWaitingRoom;
    private LocalDateTime joinTime;
}