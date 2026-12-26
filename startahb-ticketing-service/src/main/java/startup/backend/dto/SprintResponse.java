package startup.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import startup.backend.enums.SprintStatus;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SprintResponse {
    private Long id;
    private Long boardId;
    private String name;
    private String title;
    private String goal;
    private LocalDate startDate;
    private LocalDate endDate;
    private SprintStatus status;
}
