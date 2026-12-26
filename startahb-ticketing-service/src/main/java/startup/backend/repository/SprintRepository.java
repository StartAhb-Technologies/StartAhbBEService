package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.CreateSprint;

import java.util.List;

@Repository
public interface SprintRepository extends JpaRepository<CreateSprint, Long> {

    List<CreateSprint> findByBoardId(Long boardId);

    List<CreateSprint> findByBoardIdOrderByIdAsc(Long boardId);
}