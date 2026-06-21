package com.startahb.crm.tracking.service.impl;




import com.startahb.crm.tracking.dto.request.TimesheetEntryRequest;
import com.startahb.crm.tracking.dto.request.TimesheetRequest;
import com.startahb.crm.tracking.dto.response.ApiResponse;
import com.startahb.crm.tracking.dto.response.TimesheetHistoryResponse;
import com.startahb.crm.tracking.dto.response.TimesheetResponse;
import com.startahb.crm.tracking.entity.timesheet.Timesheet;
import com.startahb.crm.tracking.entity.timesheet.TimesheetEntry;
import com.startahb.crm.tracking.entity.timesheet.TimesheetType;
import com.startahb.crm.tracking.repository.TimesheetEntryRepository;
import com.startahb.crm.tracking.repository.TimesheetRepository;
import com.startahb.crm.tracking.service.TimesheetService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class TimesheetServiceImpl implements TimesheetService {

    private final TimesheetEntryRepository timesheetEntryRepository;
    private final TimesheetRepository timesheetRepository;

    @Autowired
    public TimesheetServiceImpl(
            TimesheetEntryRepository timesheetEntryRepository,
            TimesheetRepository timesheetRepository
    ) {
        this.timesheetEntryRepository = timesheetEntryRepository;
        this.timesheetRepository = timesheetRepository;
    }

    // CREATE / UPDATE TIMESHEET
    @Override
    @Transactional
    public ApiResponse<Void> logTimeSheet(TimesheetRequest req, Long userId) {

        LocalDate start = req.getStartDate();
        LocalDate end = req.getEndDate();

        if (req.getEntries() == null || req.getEntries().isEmpty()) {
            return ApiResponse.failure("No entries provided", 400);
        }

        // Normalize dates
        if (req.getTimesheetType() == TimesheetType.WEEKLY) {
            start = start.with(DayOfWeek.MONDAY);
            end = start.plusDays(6);
        } else if (req.getTimesheetType() == TimesheetType.MONTHLY) {
            YearMonth ym = YearMonth.from(start);
            start = ym.atDay(1);
            end = ym.atEndOfMonth();
        }

        // Validate duplicate dates
        Set<LocalDate> dates = new HashSet<>();
        for (TimesheetEntryRequest e : req.getEntries()) {
            if (!dates.add(e.getWorkDate())) {
                return ApiResponse.failure(
                        "Duplicate entry for date: " + e.getWorkDate(), 400);
            }
        }

        // Validate hours and future dates
        LocalDate today = LocalDate.now();
        for (TimesheetEntryRequest e : req.getEntries()) {
            if (e.getWorkDate().isAfter(today)) {
                return ApiResponse.failure(
                        "Cannot log future date: " + e.getWorkDate(), 400);
            }
            if (e.getHoursWorked() < 0 || e.getHoursWorked() > 24) {
                return ApiResponse.failure(
                        "Hours must be between 0 and 24", 400);
            }
        }

        // Check existing hours
        for (TimesheetEntryRequest e : req.getEntries()) {
            Double existing =
                    timesheetEntryRepository.getTotalHoursForUserOnDate(
                            userId, e.getWorkDate());
            if (existing == null) existing = 0.0;
            if (existing + e.getHoursWorked() > 24) {
                return ApiResponse.failure(
                        "Cannot log more than 24 hours on " + e.getWorkDate(), 400);
            }
        }

        Timesheet existing =
                timesheetRepository.findByUserIdAndStartDateAndEndDate(
                        userId, start, end);

        List<TimesheetEntry> entries = req.getEntries().stream()
                .map(e -> TimesheetEntry.builder()
                        .workDate(e.getWorkDate())
                        .hoursWorked(e.getHoursWorked())
                        .userId(userId)
                        .build())
                .toList();

        try {
            Timesheet ts;

            if (existing != null) {
                existing.setJob(req.getJob());
                existing.setProjectId(req.getProjectId());
                existing.setTotalHours(
                        req.getEntries().stream()
                                .mapToDouble(TimesheetEntryRequest::getHoursWorked)
                                .sum());
                existing.setTimesheetType(req.getTimesheetType());
                existing.setStatus("pending");
                existing.setEditable(false);

                ts = timesheetRepository.save(existing);

                timesheetEntryRepository.deleteByTimesheetId(ts.getId());
            } else {
                ts = Timesheet.builder()
                        .userId(userId)
                        .startDate(start)
                        .endDate(end)
                        .timesheetType(req.getTimesheetType())
                        .job(req.getJob())
                        .projectId(req.getProjectId())
                        .totalHours(
                                req.getEntries().stream()
                                        .mapToDouble(TimesheetEntryRequest::getHoursWorked)
                                        .sum())
                        .status("pending")
                        .editable(false)
                        .build();

                ts = timesheetRepository.save(ts);
            }

            for (TimesheetEntry entry : entries) {
                entry.setTimesheet(ts);
            }
            timesheetEntryRepository.saveAll(entries);

        } catch (DataIntegrityViolationException ex) {
            return ApiResponse.failure(
                    "Timesheet already submitted for this period", 409);
        } catch (Exception ex) {
         //   log.error("Error saving timesheet", ex);
            return ApiResponse.failure(
                    "Unable to save timesheet", 500);
        }

        return ApiResponse.success(
                "Timesheet raised successfully", null, 200);
    }

//    @Override
//    public ApiResponse<Void> logTimeSheet(TimesheetRequest request, Long userId) {
//        return null;
//    }

    // =========================
    // READ TIMESHEET
    // =========================
    @Override
    @Transactional
    public ApiResponse<TimesheetResponse> getTimesheet(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        // Your existing logic 그대로 유지
        // (no change needed)
        return null; // keep your existing method body here
    }

    // =========================
    // HISTORY
    // =========================
    @Override
    @Transactional
    public ApiResponse<List<TimesheetHistoryResponse>> getTimesheetHistory(Long userId) {
        List<Timesheet> list = timesheetRepository.findByUserId(userId);
        return ApiResponse.success(
                "Timesheet history fetched",
                list.stream().map(this::mapToHistory).toList(),
                200
        );
    }

    @Override
    @Transactional
    public ApiResponse<List<TimesheetHistoryResponse>> getAllTimesheetHistory() {
        List<Timesheet> list = timesheetRepository.findAll();
        return ApiResponse.success(
                "All timesheets fetched",
                list.stream().map(this::mapToHistory).toList(),
                200
        );
    }

    // =========================
    // APPROVAL FLOW
    // =========================
    @Override
    @Transactional
    public ApiResponse<Void> approveTimesheet(Long timesheetId, Long approverUserId) {
        Timesheet ts = timesheetRepository.findById(timesheetId).orElse(null);
        if (ts == null) return ApiResponse.failure("Timesheet not found", 404);

        ts.setStatus("approved");
        ts.setEditable(false);
        timesheetRepository.save(ts);

        return ApiResponse.success("Timesheet approved", null, 200);
    }

    @Override
    @Transactional
    public ApiResponse<Void> rejectTimesheet(
            Long timesheetId,
            Long approverUserId,
            String reason
    ) {
        Timesheet ts = timesheetRepository.findById(timesheetId).orElse(null);
        if (ts == null) return ApiResponse.failure("Timesheet not found", 404);

        ts.setStatus("rejected");
        ts.setEditable(true);
        timesheetRepository.save(ts);

        return ApiResponse.success("Timesheet rejected", null, 200);
    }

    private TimesheetHistoryResponse mapToHistory(Timesheet t) {
        return TimesheetHistoryResponse.builder()
                .id(t.getId())
                .startDate(t.getStartDate())
                .endDate(t.getEndDate())
                .totalHours(t.getTotalHours())
                .timesheetType(t.getTimesheetType())
                .status(t.getStatus())
                .build();
    }
}
