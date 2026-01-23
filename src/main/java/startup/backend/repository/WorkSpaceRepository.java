package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import startup.backend.entity.WorkSpace;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkSpaceRepository extends JpaRepository<WorkSpace,Long> {

    Optional<List<WorkSpace>> findByOwnerId(Long uerId);// user.id

    boolean existsByName(String workSpaceName);
}
