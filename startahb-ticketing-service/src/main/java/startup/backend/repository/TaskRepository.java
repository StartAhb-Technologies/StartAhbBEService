package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import startup.backend.entity.Task;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByParentId(Long parentId);

    List<Task> findByParentIdIsNull();

    List<Task> findByAssignedTo(Long assignedTo);

    // ===================== BOARD / BACKLOG QUERIES (NEW) =====================

    /** Tasks on a board that haven't been placed into a sprint yet (the plain backlog). */
    List<Task> findByBoardIdAndSprintIdIsNullOrderByTaskNumberAsc(Long boardId);

    /** Tasks that belong to a specific sprint. */
    List<Task> findBySprintIdOrderByTaskNumberAsc(Long sprintId);

    /** All tasks on a board, used e.g. when deleting/recomputing a board. */
    List<Task> findByBoardIdOrderByTaskNumberAsc(Long boardId);

    /**
     * Highest taskNumber currently used on a board, so the next created task
     * can be numbered boardMax + 1 (starting at 1 if the board has none yet).
     */
    @Query("SELECT MAX(t.taskNumber) FROM Task t WHERE t.boardId = :boardId")
    Optional<Long> findMaxTaskNumberForBoard(@Param("boardId") Long boardId);
}
