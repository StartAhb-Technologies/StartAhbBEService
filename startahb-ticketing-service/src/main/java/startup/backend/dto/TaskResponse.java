package startup.backend.dto;

import lombok.Builder;
import lombok.Data;
import startup.backend.enums.TaskPriority;
import startup.backend.enums.TaskStatus;
import startup.backend.enums.TaskType;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TaskResponse {

    private Long id;

    /**
     * Jira-style display key, e.g. "INA-4141". Built as
     * board.keyPrefix + "-" + taskNumber. Null for tasks with no board.
     */
    private String key;

    private Long parentId;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private TaskType type;
    private Long assignedTo;

    // Display fields for Assignee details and Sprint display
    private String assignedToName;
    private String assignedToInitials;
    private String sprintName;

    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<TaskResponse> children;

    // Board & Backlog fields
    private Long boardId;
    private Long sprintId;
    private Integer storyPoints;
    private String version;
    private String labels;
}