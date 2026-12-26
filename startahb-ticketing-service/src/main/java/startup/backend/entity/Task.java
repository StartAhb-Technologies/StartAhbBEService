package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import startup.backend.enums.TaskPriority;
import startup.backend.enums.TaskStatus;
import startup.backend.enums.TaskType;

import java.time.LocalDateTime;

@Entity
@Table(name = "task")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Self-referencing parent task
     * NULL -> root ticket
     */
    @Column(name = "parent_id")
    private Long parentId;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType type;

    private Long assignedTo;   // userId of agent
    private Long createdBy;    // userId from JWT

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ===================== BOARD / BACKLOG FIELDS (NEW) =====================

    /**
     * Which board this task/ticket belongs to. NULL for tasks created before
     * boards existed, or personal tasks that were never put on a board.
     */
    @Column(name = "board_id")
    private Long boardId;

    /**
     * Which sprint this task is currently in. NULL means it's sitting in the
     * board's plain backlog (not yet planned into a sprint).
     */
    @Column(name = "sprint_id")
    private Long sprintId;

    /**
     * Sequential number scoped to a single board, used to build the
     * Jira-style display key (board.keyPrefix + "-" + taskNumber), e.g. "INA-4141".
     * NULL for tasks that don't belong to a board.
     */
    @Column(name = "task_number")
    private Long taskNumber;

    /**
     * Estimation points shown in the backlog table.
     */
    @Column(name = "story_points")
    private Integer storyPoints;

    /**
     * Free-text release/fix version, e.g. "202609.1.0" (matches the
     * "Version" column in the backlog table).
     */
    @Column(length = 100)
    private String version;

    /**
     * Simple comma-separated label list, e.g. "Integrated Copilot,AI drafts review flow".
     * Kept as a flat string for now rather than a full tag-management system —
     * a dedicated Label entity + join table is a reasonable next step if labels
     * need their own colors/filters/autocomplete.
     */
    @Column(length = 500)
    private String labels;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = TaskStatus.TO_DO;
        }
    }

    @PreUpdate
    public void onUpdate() {

        this.updatedAt = LocalDateTime.now();
    }
}
