package startup.backend.service;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import startup.backend.Exception.BoardNotFoundException;
import startup.backend.dto.response.*;
import startup.backend.entity.SummaryBoard;
import startup.backend.entity.WorkItem;
import startup.backend.repository.SummaryBoardRepository;
import startup.backend.repository.WorkItemRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardSummaryService {

    private final SummaryBoardRepository boardRepository;
    private final WorkItemRepository workItemRepository;

    public BoardSummaryResponse getSummary(Long boardId, Long userId) {

        if (boardId == null || boardId <= 0) {
            throw new IllegalArgumentException("Invalid board ID");
        }

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        SummaryBoard board = boardRepository.findByIdAndUserId(boardId, userId)
                .orElseThrow(() ->
                        new BoardNotFoundException(
                                "Board not found or access denied"
                        )
                );

        Long id = board.getId();

        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        LocalDate today = LocalDate.now();
        LocalDate sevenDaysLater = today.plusDays(7);

        long totalWorkItems = workItemRepository.countTotal(id);
        long completed = workItemRepository.countCompleted(id);
        long updated = workItemRepository.countUpdatedSince(id, sevenDaysAgo);
        long created = workItemRepository.countCreatedSince(id, sevenDaysAgo);
        long dueSoon = workItemRepository.countDueSoon(
                id, today, sevenDaysLater
        );

        return BoardSummaryResponse.builder()
                .boardId(id)
                .totalWorkItems(totalWorkItems)
                .completed(completed)
                .updated(updated)
                .created(created)
                .dueSoon(dueSoon)
                .build();
    }

    public StatusOverviewResponse getStatusOverview(Long boardId, Long userId) {
        SummaryBoard board = boardRepository.findByIdAndUserId(boardId, userId)
                .orElseThrow(() -> new BoardNotFoundException("Board not found or access denied"));

        List<Object[]> results = workItemRepository.countWorkItemsByStatus(board.getId());
        List<StatusOverviewResponse.StatusCount> statuses = results.stream()
                .map(row -> StatusOverviewResponse.StatusCount.builder()
                        .name((String) row[0])
                        .count(((Number) row[1]).longValue())
                        .build())
                .toList();

        long totalWorkItems = statuses.stream()
                .mapToLong(StatusOverviewResponse.StatusCount::getCount)
                .sum();

        return StatusOverviewResponse.builder()
                .boardId(board.getId())
                .totalWorkItems(totalWorkItems)
                .statuses(statuses)
                .build();
    }

    public RecentActivityResponse getRecentActivity(
            Long boardId,
            Long userId) {

        // 1. Validate board ID
        if (boardId == null || boardId <= 0) {
            throw new IllegalArgumentException("Invalid board ID");
        }

        // 2. Validate user ID
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        // 3. Verify board ownership
        SummaryBoard board = boardRepository
                .findByIdAndUserId(boardId, userId)
                .orElseThrow(() -> new BoardNotFoundException(
                        "Board not found or access denied"));

        // 4. Fetch the 10 most recently updated work items
        List<WorkItem> workItems =
                workItemRepository.findRecentActivities(
                        board.getId(),
                        PageRequest.of(0, 10));

        // 5. Convert work items into activity DTOs
        List<RecentActivityResponse.ActivityItem> activities =
                workItems.stream()
                        .map(item -> {
                            boolean newlyCreated =
                                    item.getCreatedAt() != null
                                            && item.getCreatedAt().equals(
                                            item.getUpdatedAt());

                            return RecentActivityResponse.ActivityItem
                                    .builder()
                                    .workItemId(item.getId())
                                    .title(item.getTitle())
                                    .action(newlyCreated
                                            ? "Work item created"
                                            : "Work item updated")
                                    .status(item.getStatus())
                                    .priority(item.getPriority())
                                    .workType(item.getWorkType())
                                    .activityAt(item.getUpdatedAt())
                                    .build();
                        })
                        .toList();

        // 6. Return the response
        return RecentActivityResponse.builder()
                .boardId(board.getId())
                .activities(activities)
                .build();
    }

    public PriorityBreakdownResponse getPriorityBreakdown(Long boardId, Long userId) {

        if (boardId == null || boardId <= 0) {
            throw new IllegalArgumentException("Invalid board ID");
        }

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        SummaryBoard board = boardRepository.findByIdAndUserId(boardId, userId)
                .orElseThrow(() ->
                        new BoardNotFoundException("Board not found or access denied"));

        List<Object[]> results = workItemRepository.countWorkItemsByPriority(board.getId());

        List<PriorityBreakdownResponse.PriorityCount> priorities = results.stream()
                .map(row -> PriorityBreakdownResponse.PriorityCount.builder()
                        .name((String) row[0])
                        .count(((Number) row[1]).longValue())
                        .build())
                .toList();
        long totalWorkItems = priorities.stream()
                .mapToLong(PriorityBreakdownResponse.PriorityCount::getCount)
                .sum();

        return PriorityBreakdownResponse.builder()
                .boardId(board.getId())
                .totalWorkItems(totalWorkItems)
                .priorities(priorities)
                .build();
    }


    public WorkTypeDistributionResponse getWorkTypeDistribution(
            Long boardId,
            Long userId) {

        if (boardId == null || boardId <= 0) {
            throw new IllegalArgumentException("Invalid board ID");
        }

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        SummaryBoard board = boardRepository.findByIdAndUserId(boardId, userId)
                .orElseThrow(() ->
                        new BoardNotFoundException(
                                "Board not found or access denied"
                        ));

        List<Object[]> results =
                workItemRepository.countWorkItemsByType(board.getId());

        List<WorkTypeDistributionResponse.WorkTypeCount> workTypes =
                results.stream()
                        .map(row ->
                                WorkTypeDistributionResponse.WorkTypeCount.builder()
                                        .name(row[0] == null
                                                ? "Unassigned"
                                                : row[0].toString())
                                        .count(((Number) row[1]).longValue())
                                        .build()
                        )
                        .toList();

        long totalWorkItems = workTypes.stream()
                .mapToLong(
                        WorkTypeDistributionResponse.WorkTypeCount::getCount
                )
                .sum();

        return WorkTypeDistributionResponse.builder()
                .boardId(board.getId())
                .totalWorkItems(totalWorkItems)
                .workTypes(workTypes)
                .build();
    }
}
