package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.Task;

import java.util.List;

@Repository
public interface TasksRepository extends JpaRepository<Task,Long> {

    List<Task> findByListsId(Long listsId);

    boolean existsByTitle(String name);
}
