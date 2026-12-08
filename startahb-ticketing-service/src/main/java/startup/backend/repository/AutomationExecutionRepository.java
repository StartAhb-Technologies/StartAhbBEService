
package startup.backend.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import startup.backend.entity.AutomationExecution;

import java.util.List;
import java.util.Optional;

public interface AutomationExecutionRepository
        extends JpaRepository<AutomationExecution, Long> {

    List<AutomationExecution>
    findByAutomation_IdOrderByStartedAtDesc(
            Long automationId,
            Pageable pageable
    );

    Optional<AutomationExecution> findByIdAndAutomation_Id(
            Long executionId,
            Long automationId
    );
}
