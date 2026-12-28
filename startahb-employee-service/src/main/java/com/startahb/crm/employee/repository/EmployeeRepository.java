package com.startahb.crm.employee.repository;

import com.startahb.crm.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    boolean existsByUserId(Long userId);
    boolean existsByEmployeeId(String employeeId);

    @Query("""
        SELECT e FROM Employee e
        WHERE (:role IS NULL OR :role = '' OR UPPER(e.role) = UPPER(:role))
          AND (:managerId IS NULL OR e.managerId = :managerId)
          AND (
            :search IS NULL OR :search = '' OR
            LOWER(e.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(e.employeeId) LIKE LOWER(CONCAT('%', :search, '%'))
          )
        ORDER BY e.name ASC
    """)
    List<Employee> searchDirectory(
            @Param("search") String search,
            @Param("role") String role,
            @Param("managerId") Long managerId
    );
}

