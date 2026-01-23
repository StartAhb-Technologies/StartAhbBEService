package startup.backend.repository.timesheet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.project.Project;

import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project,Integer> {

    Project findByProjectName(String projectName);

    Optional<Project> findByProjectId(String projectId);

}
