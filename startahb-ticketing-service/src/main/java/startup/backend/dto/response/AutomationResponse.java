package startup.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AutomationResponse {

    private Long id;
    private Long boardId;
    private String name;
    private String description;
    private String setupStatus;
    private boolean enabled;
    private String executionStatus;
    private LocalDateTime lastExecutedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
