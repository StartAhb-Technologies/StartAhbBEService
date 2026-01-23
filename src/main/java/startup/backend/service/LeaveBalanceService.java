package startup.backend.service;

import startup.backend.dto.LeaveBalanceDTO;
import java.util.List;

public interface LeaveBalanceService {

    LeaveBalanceDTO getLeaveBalance(Long userId);

    String generateYearlyBalance();

    String updateBalance(Long userId, LeaveBalanceDTO dto);

    List<LeaveBalanceDTO> getReport();
}
