package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import startup.backend.entity.BoardAutomation;

import java.util.List;
import java.util.Optional;

public interface BoardAutomationRepository extends JpaRepository<BoardAutomation, Long> {

    List<BoardAutomation> findByBoard_IdOrderByCreatedAtDesc(
            Long boardId
    );

    Optional<BoardAutomation> findByIdAndBoard_Id(
            Long id,
            Long boardId
    );

    long countByBoard_Id(Long boardId);
}
