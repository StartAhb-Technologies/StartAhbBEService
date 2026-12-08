package startup.backend.dto.response;

import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PriorityBreakdownResponse {
    private Long boardId;
    private long totalWorkItems;
    private List<PriorityCount> priorities;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PriorityCount {
        private String name;
        private long count;
    }
}
