package startup.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import startup.backend.enums.SpaceMemberRole;

import java.time.LocalDateTime;

import static startup.backend.enums.SpaceMemberRole.MEMBER;
/**
 * Links a user to a space. This table did not exist before — memberCount on
 * Space was previously a hardcoded transient value (always "1"), and there
 * was no way to add or remove members at all.
 */

@Entity
@Table(name = "space_member",
        uniqueConstraints = @UniqueConstraint(columnNames = {"space_id", "user_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class SpaceMember
{
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "space_id", nullable = false)
        private Long spaceId;

        @Column(name = "user_id", nullable = false)
        private Long userId;

        private String color;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private SpaceMemberRole role; // SpaceMemberRole.OWNER / MEMBER, stored as plain string like TaskStatus etc. elsewhere in this codebase

        private LocalDateTime joinedAt;

        private Long assignedBy;

        @PrePersist
        public void onCreate() {
            this.joinedAt = LocalDateTime.now();
            if (this.role == null) {
                this.role = MEMBER;
            }
        }
    }


