package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.EmployeeAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmployeeAddressRepository extends JpaRepository<EmployeeAddress, Long> {
    Optional<EmployeeAddress> findByEmployee_Id(Long employeeId);
}