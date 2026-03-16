package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.dto.SpaceDTO;
import startup.backend.entity.Space;

import java.util.List;

@Repository
public interface SpaceRepository extends JpaRepository<Space,Long> {

    List<Space>  findByWorkspaceId(Long workSpaceId); // workspace.id;
    boolean existsByName(String taskName);
}
