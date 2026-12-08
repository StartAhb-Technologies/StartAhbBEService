
package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "automation_executions",
        indexes = {
                @Index(
                        name = "idx_execution_automation_started",
                        columnList = "automation_id, started_at"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutomationExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "automation_id", nullable = false)
    private BoardAutomation automation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BoardAutomation.ExecutionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExecutionMode mode;

    @Column(nullable = false, updatable = false)
    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;

    @Column(length = 1000)
    private String resultMessage;

    @Column(length = 1000)
    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
    }

    public enum ExecutionMode {
        DRY_RUN,
        ACTUAL
    }
}
