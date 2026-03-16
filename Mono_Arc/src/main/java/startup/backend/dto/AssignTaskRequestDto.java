package startup.backend.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Builder
public class AssignTaskRequestDto {

    private Long taskId;

    private List<Long> userIds;

}
