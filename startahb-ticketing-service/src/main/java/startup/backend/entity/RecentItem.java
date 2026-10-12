
package startup.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import startup.backend.enums.RecentItemType;

import java.time.Instant;

@Entity
@Table(
        name = "recent_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_recent_user_item_type",
                        columnNames = {"user_id", "item_id", "item_type"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_recent_user_accessed",
                        columnList = "user_id, last_accessed_at"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class RecentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 30)
    private RecentItemType itemType;

    @Column(name = "space_id")
    private Long spaceId;

    @Column(name = "last_accessed_at", nullable = false)
    private Instant lastAccessedAt;

    @PrePersist
    protected void onCreate() {
        if (lastAccessedAt == null) {
            lastAccessedAt = Instant.now();
        }
    }
}