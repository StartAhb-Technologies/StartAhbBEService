package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.dto.UserHomeResponse;
import com.example.Start_up_crm_client_service.entity.UserHome;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserHomeRepository extends JpaRepository<UserHome, Long> {

    Optional<UserHome> findByEmployeeId(Long employeeId);
    void deleteByEmployeeId(@NonNull Long employeeId);
}
