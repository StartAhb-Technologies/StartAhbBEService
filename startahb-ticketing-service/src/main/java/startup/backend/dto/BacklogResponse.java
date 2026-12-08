package startup.backend.dto;

import lombok.Builder;
import lombok.Data;
import startup.backend.enums.SprintStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * Full shape needed to render the Jira-style "Backlogs" screen in one call:
 * the board itself, each sprint (with its tasks and a status-count summary
 * for the little colored pills next to each sprint header), and the plain
 * backlog group (tasks with no sprint yet).
 */
@Data
@Builder
public class BacklogResponse {

    private BoardResponse board;

    private List<SprintGroup> sprints;

    private BacklogGroup backlog;   // sprintId == null tasks

    @Data
    @Builder
    public static class SprintGroup {
        private Long sprintId;
        private String name;
        private String goal;
        private LocalDate startDate;
        private LocalDate endDate;
        private SprintStatus status;
        private StatusSummary statusSummary;
        private List<TaskResponse> tasks;
    }

    @Data
    @Builder
    public static class BacklogGroup {
        private List<TaskResponse> tasks;
    }

    /**
     * Counts shown as the small colored numbers next to each sprint
     * (e.g. "8  11  3" for To Do / In Progress / Done).
     */
    @Data
    @Builder
    public static class StatusSummary {
        private long toDo;
        private long inProgress;
        private long done;   // IN_REVIEW + COMPLETE both count as "done enough to show progress"
    }
}
