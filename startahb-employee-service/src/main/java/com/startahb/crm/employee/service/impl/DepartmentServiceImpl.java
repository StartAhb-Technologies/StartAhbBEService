package com.startahb.crm.employee.service.impl;

import com.startahb.crm.employee.dto.response.DepartmentResponse;
import com.startahb.crm.employee.entity.Department;
import com.startahb.crm.employee.repository.DepartmentRepository;
import com.startahb.crm.employee.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    private String normalizeName(String name) {
        if (name == null) return null;
        String trimmed = name.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private DepartmentResponse toResponse(Department department) {
        return DepartmentResponse.builder()
                .id(department.getId())
                .name(department.getName())
                .build();
    }

    @Override
    @Transactional
    public DepartmentResponse createDepartment(String name) {
        String cleanName = normalizeName(name);
        if (cleanName == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department name is required.");
        }

        if (departmentRepository.existsByNameIgnoreCase(cleanName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Department already exists: " + cleanName);
        }

        Department department = Department.builder()
                .name(cleanName)
                .build();

        return toResponse(departmentRepository.save(department));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAllByOrderByNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {
        return toResponse(getDepartmentEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Department getDepartmentEntityById(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid departmentId is required.");
        }
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found with id: " + id));
    }
}
