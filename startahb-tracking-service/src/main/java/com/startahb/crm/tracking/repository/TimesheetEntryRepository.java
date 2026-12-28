package com.startahb.crm.tracking.repository;

import com.startahb.crm.tracking.entity.timesheet.TimesheetEntry;
import com.startahb.crm.tracking.entity.timesheet.TimesheetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TimesheetEntryRepository extends JpaRepository<TimesheetEntry,Long> {
    
    @Query(value="select t.work_date,t.hours_worked from timesheet_entries t where t.user_id=:userId "
            +"AND t.work_date BETWEEN :startDate AND :endDate" ,nativeQuery = true)
    List<Object[]> getTimesheetEntries(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Optional helper - find by timesheet id
    List<TimesheetEntry> findByTimesheetId(Long timesheetId);

    // Sum of hours for a user on a specific date (ignore REJECTED timesheets)
    @Query(value = "select sum(te.hours_worked) from timesheet_entries te " +
            "join timesheet ts on ts.id = te.timesheet_id " +
            "where te.user_id = :userId and te.work_date = :date and ts.status <> 'REJECTED'", nativeQuery = true)
    Double getTotalHoursForUserOnDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    //added new methodes

    List<TimesheetEntry> findByTimesheetIdOrderByWorkDateAsc(Long timesheetId);

    @Query(value = "select sum(te.hours_worked) from timesheet_entries te " +
            "join timesheet ts on ts.id = te.timesheet_id " +
            "where te.user_id = :userId and te.work_date = :date and ts.status <> 'REJECTED' " +
            "and (:excludeTsId is null or ts.id <> :excludeTsId)", nativeQuery = true)
    Double getTotalHoursForUserOnDateExcludingTimesheet(
            @Param("userId") Long userId,
            @Param("date") LocalDate date,
            @Param("excludeTsId") Long excludeTsId);

    @Query("SELECT DISTINCT te.workDate FROM TimesheetEntry te JOIN te.timesheet ts " +
            "WHERE te.userId = :userId AND te.workDate BETWEEN :startDate AND :endDate " +
            "AND ts.status IN :statuses")
    List<LocalDate> findLockedDatesForUserInRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("statuses") List<TimesheetStatus> statuses);

    @Modifying
    @Transactional
    @Query("DELETE FROM TimesheetEntry te WHERE te.timesheet.id = :tsId")
    void deleteByTimesheetId(@Param("tsId") Long tsId);





}
