package startup.backend.dto;

import lombok.Builder;
import lombok.Data;
import startup.backend.enums.TaskType;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ForYouActivityResponse {

    private Long id;

    private String title;

    private String type;

    private TaskType taskType;

    private String key;

    private String space;

    private List<ForYouUserResponse> users;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String date;

    private boolean starred;

    private boolean viewed;
}