
package startup.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import startup.backend.dto.response.*;
import startup.backend.service.BoardSummaryService;
import startup.backend.util.JwtTokenUtil;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardSummaryController {

    private final BoardSummaryService boardSummaryService;
    private final JwtTokenUtil jwtTokenUtil;

    @GetMapping("/{boardId}/summary")
    public ResponseEntity<BoardSummaryResponse> getSummary(
            @PathVariable Long boardId,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        BoardSummaryResponse response = boardSummaryService.getSummary(boardId, userId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{boardId}/status-overview")
    public ResponseEntity<StatusOverviewResponse> getStatusOverview(
            @PathVariable Long boardId, HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        return ResponseEntity.ok(boardSummaryService.getStatusOverview(boardId, userId));
    }

    @GetMapping("/{boardId}/recent-activity")
    public ResponseEntity<RecentActivityResponse> getRecentActivity(
            @PathVariable Long boardId,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        RecentActivityResponse response =
                boardSummaryService.getRecentActivity(
                        boardId,
                        userId
                );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/{boardId}/priority-breakdown")
    public ResponseEntity<PriorityBreakdownResponse> getPriorityBreakdown(
            @PathVariable Long boardId,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        PriorityBreakdownResponse response = boardSummaryService.getPriorityBreakdown(boardId, userId);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/{boardId}/work-type-distribution")
    public ResponseEntity<WorkTypeDistributionResponse> getWorkTypeDistribution(
            @PathVariable Long boardId,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        WorkTypeDistributionResponse response =
                boardSummaryService.getWorkTypeDistribution(
                        boardId,
                        userId
                );

        return ResponseEntity.ok(response);
    }
}
