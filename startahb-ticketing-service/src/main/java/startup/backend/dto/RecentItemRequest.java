package startup.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import startup.backend.enums.RecentItemType;

@Getter
@Setter
@NoArgsConstructor
public class RecentItemRequest {

    @NotNull(message = "Item ID is required")
    @Positive(message = "Item ID must be positive")
    private Long itemId;

    @NotNull(message = "Item type is required")
    private RecentItemType itemType;

    private Long spaceId;
}
