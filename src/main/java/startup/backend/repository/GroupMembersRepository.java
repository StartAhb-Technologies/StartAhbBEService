package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.GroupMembers;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupMembersRepository extends JpaRepository<GroupMembers,Long> {

    Optional<GroupMembers> findByGroupIdAndUserId(Long groupId, Long userId);

    Optional<List<GroupMembers>> findByGroupId(Long groupId);

    boolean existsByGroupIdAndUserId(Long groupId,Long userId);
}
