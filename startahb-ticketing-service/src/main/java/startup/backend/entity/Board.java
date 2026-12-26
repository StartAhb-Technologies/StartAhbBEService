package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * A Board groups tasks under one namespace (e.g. "Team Board - Trifacta classic").
 * The keyPrefix (e.g. "INA", "PIA") is combined with a per-board sequential
 * taskNumber to form a Jira-style ticket key such as "INA-4141".
 */
@Entity
@Table(name = "board")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Board {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "space_id", nullable = false)
    private Long spaceId;
    @Column(nullable = false)
    private String name;

    /**
     * Short prefix used to build ticket keys, e.g. "INA" -> "INA-4141".
     * Must be unique across boards.
     */
    @Column(nullable = false, unique = true, length = 50)
    private String keyPrefix;

    private Long createdBy;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    private String updatedName;
    private String updatedKeyPrefix;
}
