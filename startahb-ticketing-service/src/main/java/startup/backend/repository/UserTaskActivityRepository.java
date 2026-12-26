package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.UserTaskActivity;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserTaskActivityRepository
        extends JpaRepository<UserTaskActivity, Long> {

    Optional<UserTaskActivity> findByUserIdAndTaskId(
            Long userId,
            Long taskId
    );

    List<UserTaskActivity> findByUserIdAndStarredTrueOrderByUpdatedAtDesc(
            Long userId
    );

    List<UserTaskActivity> findByUserIdAndViewedTrueOrderByLastViewedAtDesc(
            Long userId
    );

    List<UserTaskActivity> findByUserIdAndLastWorkedAtIsNotNullOrderByLastWorkedAtDesc(
            Long userId
    );
}