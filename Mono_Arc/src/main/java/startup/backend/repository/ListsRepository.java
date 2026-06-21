package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.Lists;

import java.util.List;

@Repository
public interface ListsRepository extends JpaRepository<Lists,Long> {

    List<Lists> findBySpaceId(Long spaceId);

    boolean existsByName(String listsName);
}
