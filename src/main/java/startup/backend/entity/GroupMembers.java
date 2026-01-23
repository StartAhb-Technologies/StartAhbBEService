package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "group_members",uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "groupId"})) // taskId and userid combination should be unique
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupMembers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private Long groupId;
}
