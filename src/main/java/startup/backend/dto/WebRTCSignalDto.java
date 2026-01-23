package startup.backend.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebRTCSignalDto {
    private String type;
    private String meetingId;
    private String fromUserId;
    private String toUserId;
    private Object data;
    private Long timestamp;
}