package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.SocialProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SocialProfileRepository extends JpaRepository<SocialProfile, Long> {


    Optional<SocialProfile> findByEmployeeId(Long employeeId);
    Optional<SocialProfile> findByUserId(Long userId);

    boolean existsByEmployeeId(Long employeeId);
}