package startup.backend.dto;

import lombok.Builder;
import lombok.Data;
import startup.backend.enums.SpaceMemberRole;

import java.time.LocalDateTime;

@Data
@Builder
public class SpaceMemberResponse {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private SpaceMemberRole role;
    private String color; // OWNER / MEMBER
    private LocalDateTime joinedAt;
}
