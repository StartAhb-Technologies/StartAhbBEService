package startup.backend.repository;

import startup.backend.entity.SummaryBoard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SummaryBoardRepository
        extends JpaRepository<SummaryBoard, Long> {

    Optional<SummaryBoard> findByIdAndUserId(
            Long boardId,
            Long userId
    );
}