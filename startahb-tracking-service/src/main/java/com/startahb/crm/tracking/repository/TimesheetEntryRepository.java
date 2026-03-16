package com.startahb.crm.tracking.repository;

import com.startahb.crm.tracking.entity.timesheet.TimesheetEntry;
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

    // Sum of hours for a user on a specific date
    @Query(value = "select sum(t.hours_worked) from timesheet_entries t where t.user_id = :userId and t.work_date = :date", nativeQuery = true)
    Double getTotalHoursForUserOnDate(@Param("userId") Long userId, @Param("date") LocalDate date);
    // Delete entries for a timesheet (JPQL)
    @Modifying
    @Transactional
    @Query("DELETE FROM TimesheetEntry te WHERE te.timesheet.id = :tsId")
    void deleteByTimesheetId(@Param("tsId") Long tsId);
}