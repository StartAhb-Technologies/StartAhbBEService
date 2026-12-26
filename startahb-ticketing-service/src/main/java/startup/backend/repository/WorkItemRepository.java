package startup.backend.repository;

import org.springframework.data.domain.Pageable;
import startup.backend.entity.WorkItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface WorkItemRepository
        extends JpaRepository<WorkItem, Long> {

    @Query("""
        SELECT COUNT(w)
        FROM WorkItem w
        WHERE w.board.id = :boardId
        """)
    long countTotal(@Param("boardId") Long boardId);

    @Query("""
        SELECT COUNT(w)
        FROM WorkItem w
        WHERE w.board.id = :boardId
          AND LOWER(w.status) = 'closed'
        """)
    long countCompleted(@Param("boardId") Long boardId);

    @Query("""
        SELECT COUNT(w)
        FROM WorkItem w
        WHERE w.board.id = :boardId
          AND w.updatedAt >= :startTime
        """)
    long countUpdatedSince(
            @Param("boardId") Long boardId,
            @Param("startTime") LocalDateTime startTime
    );

    @Query("""
        SELECT COUNT(w)
        FROM WorkItem w
        WHERE w.board.id = :boardId
          AND w.createdAt >= :startTime
        """)
    long countCreatedSince(
            @Param("boardId") Long boardId,
            @Param("startTime") LocalDateTime startTime
    );

    @Query("""
        SELECT COUNT(w)
        FROM WorkItem w
        WHERE w.board.id = :boardId
          AND w.dueDate BETWEEN :today AND :endDate
          AND LOWER(w.status) <> 'closed'
        """)
    long countDueSoon(
            @Param("boardId") Long boardId,
            @Param("today") LocalDate today,
            @Param("endDate") LocalDate endDate
    );


    @Query("""
    SELECT w.status, COUNT(w)
    FROM WorkItem w
    WHERE w.board.id = :boardId
    GROUP BY w.status
    ORDER BY w.status
    """)
    List<Object[]> countWorkItemsByStatus(
            @Param("boardId") Long boardId
    );

    @Query("""
    SELECT w
    FROM WorkItem w
    WHERE w.board.id = :boardId
    ORDER BY w.updatedAt DESC
    """)
    List<WorkItem> findRecentActivities(
            @Param("boardId") Long boardId,
            Pageable pageable
    );


    @Query("""
    SELECT w.priority, COUNT(w)
    FROM WorkItem w
    WHERE w.board.id = :boardId
    GROUP BY w.priority
    ORDER BY w.priority
    """)
    List<Object[]> countWorkItemsByPriority(
            @Param("boardId") Long boardId
    );


    @Query("""
    SELECT w.workType, COUNT(w)
    FROM WorkItem w
    WHERE w.board.id = :boardId
    GROUP BY w.workType
    ORDER BY w.workType
    """)
    List<Object[]> countWorkItemsByType(
            @Param("boardId") Long boardId
    );

    List<WorkItem> findTop10ByBoard_IdOrderByUpdatedAtDesc(Long boardId);
}