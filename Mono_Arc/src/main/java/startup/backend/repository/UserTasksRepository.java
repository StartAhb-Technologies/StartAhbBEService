package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.TaskAssignees;

import java.util.List;

@Repository
public interface UserTasksRepository extends JpaRepository<TaskAssignees,Integer> {


        boolean existsByUserIdAndTaskId(Long userId,Long taskId);

    List<TaskAssignees> findByUserId(Long userId);

    List<TaskAssignees> findByTaskId(Long taskId);
}
