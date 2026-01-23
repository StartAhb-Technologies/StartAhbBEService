package startup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
@Data
@Builder
public class TaskDTO {

    private Long id;

    @NotBlank(message = "task title can't be blank")
    @Size(min = 4)
    private String title;

    private String description;

    private String status;// TO_DO, IN_PROGRESS, COMPLETED private String priority; // LOW, MEDIUM, HIGH, URGENTprivate Long listId;

    private String priority;

    private List<Long> assigneeIds;

    private LocalDateTime startTime; // by default it may null untill logged time

    private LocalDateTime dueTime;

    @NotBlank(message = "task type is mandatory")
    private String taskType;

    private Long listsId;    // need for both Task and subtasks. ignore in get call

    private Long parentTaskId; // null for Root tasks  // ignore in get call

    List<TaskDTO> subTasks;

}
