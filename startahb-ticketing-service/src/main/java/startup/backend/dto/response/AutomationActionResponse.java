package startup.backend.dto.response;

public record AutomationActionResponse(
        String actionKey,
        String title,
        String description,
        String status,
        boolean enabled
) {
}
