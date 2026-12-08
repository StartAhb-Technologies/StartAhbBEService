package startup.backend.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import startup.backend.dto.response.BoardSummaryResponse;

@FeignClient(
        name = "reporting-service"
//        url = "${services.reporting.url}"
)
public interface ReportingClient {

    @GetMapping("/internal/boards/{boardId}/summary")
    BoardSummaryResponse getBoardSummary(
            @PathVariable("boardId") Long boardId);
}
