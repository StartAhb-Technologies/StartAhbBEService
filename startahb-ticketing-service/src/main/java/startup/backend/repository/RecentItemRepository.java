
package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import startup.backend.entity.RecentItem;
import startup.backend.enums.RecentItemType;

import java.util.List;
import java.util.Optional;

public interface RecentItemRepository extends JpaRepository<RecentItem, Long> {

    List<RecentItem> findByUserIdOrderByLastAccessedAtDesc(Long userId);

    List<RecentItem> findByUserIdAndItemTypeOrderByLastAccessedAtDesc(Long userId, RecentItemType itemType);

    Optional<RecentItem> findByUserIdAndItemIdAndItemType(Long userId, Long itemId, RecentItemType itemType);

    Optional<RecentItem> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndItemIdAndItemType(Long userId, Long itemId, RecentItemType itemType);

    void deleteByUserIdAndItemIdAndItemType(Long userId, Long itemId, RecentItemType itemType);

    @Query("""
        SELECT r
        FROM RecentItem r
        WHERE r.userId = :userId
          AND (
              :search IS NULL
              OR LOWER(CAST(r.itemId AS string))
                    LIKE LOWER(CONCAT('%', :search, '%'))
              OR LOWER(CAST(r.itemType AS string))
                    LIKE LOWER(CONCAT('%', :search, '%'))
          )
        ORDER BY r.lastAccessedAt DESC
        """)
    List<RecentItem> searchRecentItems(
            @Param("userId") Long userId,
            @Param("search") String search
    );
}