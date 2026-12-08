
package startup.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkTypeDistributionResponse {

    private Long boardId;
    private long totalWorkItems;
    private List<WorkTypeCount> workTypes;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkTypeCount {

        private String name;
        private long count;
    }
}