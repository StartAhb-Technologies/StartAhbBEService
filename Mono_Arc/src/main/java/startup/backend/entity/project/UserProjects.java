package startup.backend.entity.project;

import
        jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;

@Entity()
@Table(name="user_projects")
@Builder
public class UserProjects {

    @Id
    private int userProjectID;

    private Long userId;

    private String projectId;

}
