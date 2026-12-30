package com.startahb.crm.employee.repository;

import com.startahb.crm.employee.entity.EmployeeAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeAuditLogRepository extends JpaRepository<EmployeeAuditLog, Long> {
}