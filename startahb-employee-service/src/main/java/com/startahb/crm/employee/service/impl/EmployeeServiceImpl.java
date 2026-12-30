
package com.startahb.crm.employee.service.impl;

import com.startahb.crm.employee.dto.request.EmployeeCreateRequest;
import com.startahb.crm.employee.dto.response.EmployeeDirectoryItemResponse;
import com.startahb.crm.employee.dto.response.EmployeeResponse;
import com.startahb.crm.employee.entity.Department;
import com.startahb.crm.employee.entity.Employee;
import com.startahb.crm.employee.entity.EmployeeAuditLog;
import com.startahb.crm.employee.repository.EmployeeAuditLogRepository;
import com.startahb.crm.employee.repository.EmployeeRepository;
import com.startahb.crm.employee.service.DepartmentService;
import com.startahb.crm.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private static final Pattern PAN_PATTERN = Pattern.compile("^[A-Z]{5}[0-9]{4}[A-Z]$");

    private final EmployeeRepository employeeRepository;
    private final EmployeeAuditLogRepository auditLogRepository;
    private final DepartmentService departmentService;

    @Override
    public void createEmployee(EmployeeCreateRequest request) {

        if (request == null || request.getUserId() == null || request.getUserId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid userId is required.");
        }

        String normalizedEmail = trimToNull(request.getEmail());
        if (normalizedEmail == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required.");
        }
        normalizedEmail = normalizedEmail.toLowerCase(Locale.ROOT);

        String normalizedEmpId = trimToNull(request.getEmployeeId());
        if (normalizedEmpId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee ID is required.");
        }
        normalizedEmpId = normalizedEmpId.toUpperCase(Locale.ROOT);

        if (employeeRepository.existsByUserId(request.getUserId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee already exists for userId: " + request.getUserId());
        }
        if (employeeRepository.existsByEmployeeId(normalizedEmpId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee already exists with employeeId: " + normalizedEmpId);
        }

        BigDecimal annualCtc = request.getAnnualCtc();
        if (annualCtc != null && annualCtc.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Annual CTC must not be negative.");
        }

        String normalizedPan = trimToNull(request.getPanNumber());
        if (normalizedPan != null) {
            normalizedPan = normalizedPan.toUpperCase(Locale.ROOT);
            if (!PAN_PATTERN.matcher(normalizedPan).matches()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PAN number must match format ABCDE1234F.");
            }
        }

        Long managerId = request.getManagerId();
        if (managerId != null) {
            if (managerId <= 0 || Objects.equals(managerId, request.getUserId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid managerId.");
            }
            if (!employeeRepository.existsByUserId(managerId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reporting manager does not exist: " + managerId);
            }
        }

        String normalizedStatus = trimToNull(request.getAccountStatus());
        normalizedStatus = normalizedStatus != null ? normalizedStatus.toUpperCase(Locale.ROOT) : "ACTIVE";

        String normalizedRole = trimToNull(request.getRole());
        normalizedRole = normalizedRole != null ? normalizedRole.toUpperCase(Locale.ROOT) : null;

        Department resolvedDepartment = request.getDepartmentId() != null
                ? departmentService.getDepartmentEntityById(request.getDepartmentId())
                : null;

        Employee employee = Employee.builder()
                .userId(request.getUserId())
                .name(trimToNull(request.getName()))
                .email(normalizedEmail)
                .mobile(trimToNull(request.getMobile()))
                .organizationName(trimToNull(request.getOrganizationName()))
                .employeeId(normalizedEmpId)
                .designation(trimToNull(request.getDesignation()))
                .organizationId(trimToNull(request.getOrganizationId()))
                .domainMail(trimToNull(request.getDomainMail()))
                .department(resolvedDepartment)
                .joiningDate(request.getJoiningDate())
                .accountStatus(normalizedStatus)
                .annualCtc(annualCtc)
                .panNumber(normalizedPan)
                .workLocation(trimToNull(request.getWorkLocation()))
                .managerId(managerId)
                .managerName(trimToNull(request.getManagerName()))
                .role(normalizedRole)
                .build();

        employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDirectoryItemResponse> getDirectoryEmployees(String search, String role, Long managerId) {
        List<Employee> employees = employeeRepository.searchDirectory(
                trimToNull(search),
                trimToNull(role),
                managerId
        );

        Set<Long> managerIds = employees.stream()
                .map(Employee::getManagerId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, String> managerNames = managerIds.isEmpty()
                ? Collections.emptyMap()
                : employeeRepository.findAllById(managerIds).stream()
                .collect(Collectors.toMap(Employee::getId, Employee::getName));

        return employees.stream()
                .map(emp -> {
                    String resolvedManagerName = emp.getManagerName() != null
                            ? emp.getManagerName()
                            : managerNames.getOrDefault(emp.getManagerId(), "Admin Direct");
                    return toDirectoryResponse(emp, resolvedManagerName);
                })
                .toList();
    }

    @Override
    @Transactional
    public EmployeeDirectoryItemResponse reassignManager(Long employeeId, Long newManagerId, Long performedBy) {
        if (employeeId.equals(newManagerId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee cannot be their own reporting manager.");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found."));

        Employee newManager = employeeRepository.findById(newManagerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected manager not found."));

        if (!"ACTIVE".equalsIgnoreCase(newManager.getAccountStatus())
                || (!"MANAGER".equalsIgnoreCase(newManager.getRole()) && !"ADMIN".equalsIgnoreCase(newManager.getRole()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected user is not an active Manager or Admin.");
        }

        Long oldManagerId = employee.getManagerId();
        if (Objects.equals(oldManagerId, newManagerId)) {
            return toDirectoryResponse(employee, newManager.getName());
        }

        employee.setManagerId(newManagerId);
        employee.setManagerName(newManager.getName());
        employeeRepository.save(employee);

        auditLogRepository.save(EmployeeAuditLog.builder()
                .employeeId(employeeId)
                .action("MANAGER_REASSIGNED")
                .oldManagerId(oldManagerId)
                .newManagerId(newManagerId)
                .performedBy(performedBy)
                .build());

        return toDirectoryResponse(employee, newManager.getName());
    }

    private EmployeeDirectoryItemResponse toDirectoryResponse(Employee emp, String managerName) {
        return EmployeeDirectoryItemResponse.builder()
                .id(emp.getId())
                .empCode(emp.getEmployeeId())
                .name(emp.getName())
                .email(emp.getEmail())
                .department(emp.getDepartment() != null ? emp.getDepartment().getName() : null)
                .role(emp.getRole())
                .managerId(emp.getManagerId())
                .managerName(managerName)
                .status(emp.getAccountStatus())
                .build();
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}