package com.startahb.crm.tracking.repository;


import com.startahb.crm.tracking.entity.timesheet.Timesheet;
import com.startahb.crm.tracking.entity.timesheet.TimesheetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.startahb.crm.tracking.entity.timesheet.TimesheetStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimesheetRepository extends JpaRepository<Timesheet, Long> {

    boolean existsByUserIdAndStartDateAndEndDate(Long userId, LocalDate startDate, LocalDate endDate);

    Timesheet findByUserIdAndStartDateAndEndDate(Long userId, LocalDate startDate, LocalDate endDate);
    @Query(value = "select t.start_date,t.end_date,t.total_hours,t.timesheet_type,t.is_editable " +
            "from timesheet t where t.user_id=:userId and t.start_date=:startDate and t.end_date=:endDate",
            nativeQuery = true)
    Object getTimesheet(@Param("userId") Long userId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

    List<Timesheet> findByUserId(Long userId);

    boolean existsByUserIdAndStartDate(Long userId, LocalDate start);
    //here added new Methode
    boolean existsByUserIdAndStartDateAndStatusIn(Long userId, LocalDate start, List<TimesheetStatus> statuses);

    //added new methodes
    boolean existsByUserIdAndStartDateAndTimesheetTypeAndStatusIn(
            Long userId, LocalDate startDate, TimesheetType timesheetType, List<TimesheetStatus> statuses);

    Optional<Timesheet> findTopByUserIdAndStartDateAndEndDateAndTimesheetTypeAndStatusOrderByIdDesc(
            Long userId, LocalDate startDate, LocalDate endDate, TimesheetType timesheetType, TimesheetStatus status);

    List<Timesheet> findByUserIdAndStartDateAndEndDateAndTimesheetTypeOrderByIdDesc(
            Long userId, LocalDate startDate, LocalDate endDate, TimesheetType timesheetType);

    List<Timesheet> findByUserIdAndStartDateAndEndDateOrderByIdDesc(
            Long userId, LocalDate startDate, LocalDate endDate);

    List<Timesheet> findByUserIdOrderByIdDesc(Long userId);
    List<Timesheet> findByUserIdAndStatusNotOrderByIdDesc(Long userId, TimesheetStatus status);

    List<Timesheet> findByStatusNotOrderByIdDesc(TimesheetStatus status);
}

