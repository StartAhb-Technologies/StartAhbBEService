package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "user_task_activity",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_task",
                        columnNames = {"user_id", "task_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserTaskActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(nullable = false)
    @Builder.Default
    private boolean starred = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean viewed = false;

    private LocalDateTime firstViewedAt;

    private LocalDateTime lastViewedAt;

    private LocalDateTime lastWorkedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (firstViewedAt == null && viewed) {
            firstViewedAt = now;
        }

        if (lastViewedAt == null && viewed) {
            lastViewedAt = now;
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}