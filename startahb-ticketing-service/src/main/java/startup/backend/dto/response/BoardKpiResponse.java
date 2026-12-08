package startup.backend.dto.response;

public record BoardKpiResponse(
        long totalWorkItems,
        long completedLast7Days,
        long createdLast7Days,
        long updatedLast7Days,
        long dueNext7Days
)
{

}
