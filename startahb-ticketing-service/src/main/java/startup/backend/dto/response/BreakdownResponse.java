package startup.backend.dto.response;

import java.util.Map;

public record BreakdownResponse(
        Map<String, Long> counts
) {
}
