package com.startahb.crm.employee.repository;

import com.startahb.crm.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    boolean existsByUserId(Long userId);
    boolean existsByEmployeeId(String employeeId);
}

