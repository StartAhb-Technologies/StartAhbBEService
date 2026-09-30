package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.Dependent;
import com.example.Start_up_crm_client_service.entity.FamilyInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FamilyInfoRepository extends JpaRepository<FamilyInfo, Long> {

    Optional<FamilyInfo> findByUserId(Long userId);

}
