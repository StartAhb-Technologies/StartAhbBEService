package startup.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
public class GroupResponseDto {

    private Long groupId;      // Unique identifier for the group
    private String groupName;  // Name of the group
    private Long createdBy;    // ID of the user who created the group
    private List<Long> invalidUserIds;
    private List<Long> validUserIds;
}
