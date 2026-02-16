package com.startahb.crm.tracking.repository;

import com.startahb.crm.tracking.entity.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {
    Optional<CheckIn> findTopByUserIdOrderByCheckInTimeDesc(String userId);
}