package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.LeaveTypes;
import startup.backend.enums.LeaveType;

import java.util.List;

@Repository
public interface LeaveTypeRepository extends JpaRepository<LeaveTypes, Long> {
    boolean existsByName(LeaveType name);

    List<LeaveTypes> findByActiveTrue();
}

