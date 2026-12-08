
package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "board_automations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardAutomation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "board_id", nullable = false)
    private SummaryBoard board;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private SetupStatus setupStatus = SetupStatus.NOT_CONFIGURED;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private ExecutionStatus executionStatus =
            ExecutionStatus.NOT_EXECUTED;

    private LocalDateTime lastExecutedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum SetupStatus {
        CONFIGURED,
        NOT_CONFIGURED
    }

    public enum ExecutionStatus {
        NOT_EXECUTED,
        RUNNING,
        SUCCESS,
        FAILED
    }
}