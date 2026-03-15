package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.EmployeeCareer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmployeeCareerRepository extends JpaRepository<EmployeeCareer, Long> {
    Optional<EmployeeCareer> findByEmployee_Id(Long employeeId);
}