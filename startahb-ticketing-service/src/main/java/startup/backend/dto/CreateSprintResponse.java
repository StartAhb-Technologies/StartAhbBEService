package startup.backend.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CreateSprintResponse {

    private Long id;
    private String spaceName;
    private Long boardId;
    private String name;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}