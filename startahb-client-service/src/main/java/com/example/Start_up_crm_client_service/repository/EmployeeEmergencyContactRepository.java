package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.EmployeeEmergencyContact;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeEmergencyContactRepository
        extends JpaRepository<EmployeeEmergencyContact, Long> {

    List<EmployeeEmergencyContact> findByEmployee_Id(Long employeeId);
    void deleteByEmployee_Id(Long employeeId);
}