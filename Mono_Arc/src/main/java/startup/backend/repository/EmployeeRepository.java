package startup.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import startup.backend.entity.Employee;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee,Long> {

    // h-schema -> configured in properties file

    @Query(value ="select e.id,e.firstname,e.last_name,e.department,e.designation from {h-schema}employee e where e.org_id = :orgId"
                 ,countQuery = "SELECT COUNT(*) FROM {h-schema}employee",
                nativeQuery = true)
    Page<Object[]> findByOrgIdWithPagenation(@Param("orgId") Long orgId, Pageable pageable);
}
