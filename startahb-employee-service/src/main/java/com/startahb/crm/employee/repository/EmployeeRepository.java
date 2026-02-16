package com.startahb.crm.employee.repository;

import com.startahb.crm.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    //    to get companyname & name of employee
    Optional<Employee> findByEmail(String email);
}

