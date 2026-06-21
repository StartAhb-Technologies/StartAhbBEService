package startup.backend.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class TaskAssignResponse {

    private String message;
    private Long taskId;
    private List<Long> assignedUserIds;
    private List<Long> invalidUserIds;
    private List<Long> alreadyAssignedUsers;
}
