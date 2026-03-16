package startup.backend.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {
    private String meetingId;
    private Long senderId;
    private String username;
    private String message;
    private String type; // TEXT, EMOJI
    private Long timestamp;
}