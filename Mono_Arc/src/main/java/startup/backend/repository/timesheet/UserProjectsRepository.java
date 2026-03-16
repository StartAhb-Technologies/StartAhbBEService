package startup.backend.repository.timesheet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import startup.backend.entity.project.UserProjects;

import java.util.List;

@Repository
public interface UserProjectsRepository extends JpaRepository<UserProjects,Integer> {

    @Query(value = "select p.project_id from user_projects p where p.user_id=:userId", nativeQuery = true)
    List<String> getProjectIdsOfUser(@Param("userId") Long userId);
}
