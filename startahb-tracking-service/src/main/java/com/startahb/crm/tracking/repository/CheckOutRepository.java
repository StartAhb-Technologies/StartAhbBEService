


package com.startahb.crm.tracking.repository;

import com.startahb.crm.tracking.entity.CheckOut;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CheckOutRepository extends JpaRepository<CheckOut, Long> {

    Optional<CheckOut> findTopByUserIdAndStatusOrderByCheckInTimeDesc(
            String userId, String status
    );

    List<CheckOut> findByUserIdAndCheckInTimeBetween(
            String userId,
            LocalDateTime start,
            LocalDateTime end
    );
}
