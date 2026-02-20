package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import startup.backend.entity.Holiday;

import java.time.LocalDate;

public interface HolidayRepository extends JpaRepository<Holiday, Long>  {
    boolean existsByDate(LocalDate date);
}
