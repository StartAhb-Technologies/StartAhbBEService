package com.startahb.crm.tracking.repository;

import com.startahb.crm.tracking.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance,Long> {
    Optional<Attendance> findByUserIdAndDate(String userId, String date);
}