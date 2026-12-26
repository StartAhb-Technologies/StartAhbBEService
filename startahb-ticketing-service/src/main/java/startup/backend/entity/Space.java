package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "space")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Space {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(length = 20)
    private String color; // background color for the space icon

    @Column(length = 5)
    private String icon; // generated initial, e.g. "E" for Engineering

    private Long createdBy;
    private LocalDateTime createdAt;

    private String updatedName;

    private String updatedDescription;

    // NOTE: projectCount and memberCount used to live here as @Transient
    // fields with hardcoded defaults (0 and 1) — they were never computed
    // from real data. They're removed from the entity entirely and now
    // computed for real in SpaceService.mapToResponse() (project count from
    // BoardRepository, member count from SpaceMemberRepository) and exposed
    // only through SpaceResponse, not the entity itself.

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
