package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.EmployeeCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeCardRepository extends JpaRepository<EmployeeCard,Long> {
    Optional<EmployeeCard> findByEmployeeId(Long employeeId);
}
