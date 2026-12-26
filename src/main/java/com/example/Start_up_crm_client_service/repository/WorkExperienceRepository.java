package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.WorkExperience;
import feign.Param;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WorkExperienceRepository extends JpaRepository<WorkExperience, Long> {
    List<WorkExperience> findByEmployeeId(Long employeeId);
}
