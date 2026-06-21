package startup.backend.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_tasks",uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "taskId"})) // taskId and userid combination should be unique
@Builder
@Getter
@Setter
public class TaskAssignees {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId; // needs to check in user table before inserting

    private Long taskId;  // needs to check in task table before inserting to task table

}
