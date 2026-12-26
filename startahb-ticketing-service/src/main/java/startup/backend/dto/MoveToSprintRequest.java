package startup.backend.dto;

import lombok.Data;

@Data
public class MoveToSprintRequest {
    /** Null = move back to the plain backlog (out of any sprint). */
    private Long sprintId;
}
