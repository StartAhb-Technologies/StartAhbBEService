package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.EmployeeCompensation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeCompensationRepository extends JpaRepository<EmployeeCompensation, Long>
{
    Optional<EmployeeCompensation> findByEmployeeId(Long employeeId);

}
