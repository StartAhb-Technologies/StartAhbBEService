package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import startup.backend.entity.LeaveBalance;
import startup.backend.enums.LeaveType;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    List<LeaveBalance> findByUserId(Long userId);

    Optional<LeaveBalance> findByUserIdAndLeaveType(Long userId, LeaveType leaveType);

    boolean existsByUserIdAndLeaveType(Long userId, LeaveType leaveType);
}
