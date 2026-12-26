package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.Board;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {

    boolean existsByKeyPrefix(String keyPrefix);

    Optional<Board> findByKeyPrefix(String keyPrefix);

    // NEW — needed for Board <-> Space integration
    List<Board> findBySpaceId(Long spaceId);

    long countBySpaceId(Long spaceId);
}
