package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Profile findByUserId(Long userId);
}
