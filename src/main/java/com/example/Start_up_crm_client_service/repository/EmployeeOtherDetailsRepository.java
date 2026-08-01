package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.EmployeeOtherDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeOtherDetailsRepository extends JpaRepository<EmployeeOtherDetails, Long>
{
        List<EmployeeOtherDetails> findAllByClientCode(String clientCode);
        Optional<EmployeeOtherDetails> findByEmployeeId(Long employeeId);
}
