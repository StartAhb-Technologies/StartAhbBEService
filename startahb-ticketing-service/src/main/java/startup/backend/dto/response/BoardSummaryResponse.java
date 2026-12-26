package startup.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardSummaryResponse {

    private Long boardId;
    private long totalWorkItems;
    private long completed;
    private long updated;
    private long created;
    private long dueSoon;
}