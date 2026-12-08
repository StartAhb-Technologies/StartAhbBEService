package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.CreateSprint;
import startup.backend.entity.Space;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpaceRepository extends JpaRepository<Space, Long> {

    // Kept as-is — still useful on its own (e.g. "spaces I created").
    // No longer used alone for the main listing endpoint; see
    // SpaceService.getAllSpacesForCurrentUser(), which now also includes
    // spaces the user is a member of (not just spaces they created) —
    // that was the core bug in the original implementation.
//    List<Space> findByCreatedByOrderByCreatedAtDesc(Long userId);
//
//    Optional<Space> findTopByOrderByCreatedAtDesc();
//
//    List<CreateSprint> findByBoardId(Long boardId);
//
//    List<CreateSprint> findBySpaceName(String spaceName);

    List<Space> findByCreatedByOrderByCreatedAtDesc(Long userId);
}
