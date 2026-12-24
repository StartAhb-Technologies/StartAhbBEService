package com.startahb.crm.tracking.service.impl;

import com.startahb.crm.tracking.dto.response.TimesheetDetailsResponse;
import com.startahb.crm.tracking.client.AuthClient;
import com.startahb.crm.tracking.dto.NotificationEvent;
import com.startahb.crm.tracking.dto.request.TimesheetEntryRequest;
import com.startahb.crm.tracking.dto.request.TimesheetRequest;
import com.startahb.crm.tracking.dto.response.ApiResponse;
import com.startahb.crm.tracking.dto.response.TimesheetEntryResponse;
import com.startahb.crm.tracking.dto.response.TimesheetHistoryResponse;
import com.startahb.crm.tracking.dto.response.TimesheetResponse;
import com.startahb.crm.tracking.entity.timesheet.Timesheet;
import com.startahb.crm.tracking.entity.timesheet.TimesheetEntry;
import com.startahb.crm.tracking.entity.timesheet.TimesheetStatus;
import com.startahb.crm.tracking.entity.timesheet.TimesheetType;
import com.startahb.crm.tracking.kafka.NotificationProducer;
import com.startahb.crm.tracking.repository.TimesheetEntryRepository;
import com.startahb.crm.tracking.repository.TimesheetRepository;
import com.startahb.crm.tracking.service.TimesheetService;
import com.startahb.crm.tracking.util.JwtTokenUtil;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.format.DateTimeFormatter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class TimesheetServiceImpl implements TimesheetService {

    private final TimesheetEntryRepository timesheetEntryRepository;
    private final TimesheetRepository timesheetRepository;
    private final AuthClient authClient;
    private final NotificationProducer producer;
    private final JwtTokenUtil util;

    @Autowired
    public TimesheetServiceImpl(
            TimesheetEntryRepository timesheetEntryRepository,
            TimesheetRepository timesheetRepository,
            AuthClient authClient,
            NotificationProducer producer,
            JwtTokenUtil util
    ) {
        this.timesheetEntryRepository = timesheetEntryRepository;
        this.timesheetRepository = timesheetRepository;
        this.authClient = authClient;
        this.producer = producer;
        this.util = util;
    }

    @Override
    @Transactional
    public ApiResponse<TimesheetResponse> saveDraft(TimesheetRequest req, Long userId) {
        if (req == null) {
            return ApiResponse.failure("Request body is required", 400);
        }

        TimesheetType type = req.getTimesheetType() != null ? req.getTimesheetType() : TimesheetType.WEEKLY;
        LocalDate[] range = normalizeDateRange(req.getStartDate(), req.getEndDate(), type);
        if (range == null) {
            return ApiResponse.failure("Valid startDate is required", 400);
        }
        LocalDate start = range[0];
        LocalDate end = range[1];

        if (timesheetRepository.existsByUserIdAndStartDateAndTimesheetTypeAndStatusIn(
                userId, start, type, List.of(TimesheetStatus.PENDING, TimesheetStatus.APPROVED))) {
            return ApiResponse.failure("Timesheet already submitted for this period", 409);
        }

        Timesheet existingDraft = timesheetRepository
                .findTopByUserIdAndStartDateAndEndDateAndTimesheetTypeAndStatusOrderByIdDesc(
                        userId, start, end, type, TimesheetStatus.DRAFT)
                .orElse(null);

        Long excludeTsId = existingDraft != null ? existingDraft.getId() : null;
        String validationError = validateEntries(req.getEntries(), userId, excludeTsId, true);
        if (validationError != null) {
            return ApiResponse.failure(validationError, 400);
        }

        String userName = fetchFullName(userId, getCurrentUsername());
        double totalHours = calculateTotalHours(req.getEntries());

        Timesheet ts = existingDraft != null ? existingDraft : new Timesheet();
        ts.setUserId(userId);
        ts.setEmployeeName(userName);
        ts.setProjectName(req.getProjectName() != null ? req.getProjectName() : req.getProjectId());
        ts.setProjectId(req.getProjectId());
        ts.setJob(req.getJob());
        ts.setWorkItem(req.getWorkItem());
        ts.setStartDate(start);
        ts.setEndDate(end);
        ts.setTimesheetType(type);
        ts.setTotalHours(totalHours);
        ts.setStatus(TimesheetStatus.DRAFT);
        ts.setEditable(true);

        ts = timesheetRepository.save(ts);

        if (existingDraft != null) {
            timesheetEntryRepository.deleteByTimesheetId(ts.getId());
        }

        List<TimesheetEntry> savedEntries = saveEntriesForTimesheet(req.getEntries(), ts, userId);
        List<LocalDate> lockedDays = timesheetEntryRepository.findLockedDatesForUserInRange(
                userId, start, end, List.of(TimesheetStatus.PENDING, TimesheetStatus.APPROVED));

        return ApiResponse.success(
                "Timesheet draft saved successfully",
                buildTimesheetResponse(ts, savedEntries, lockedDays, start, end),
                200
        );
    }

    @Override
    @Transactional
    public ApiResponse<Void> logTimeSheet(TimesheetRequest req, Long userId) {
        if (req == null) {
            return ApiResponse.failure("Request body is required", 400);
        }

        TimesheetType type = req.getTimesheetType() != null ? req.getTimesheetType() : TimesheetType.WEEKLY;
        LocalDate[] range = normalizeDateRange(req.getStartDate(), req.getEndDate(), type);
        if (range == null) {
            return ApiResponse.failure("Valid startDate is required", 400);
        }
        LocalDate start = range[0];
        LocalDate end = range[1];

        if (timesheetRepository.existsByUserIdAndStartDateAndTimesheetTypeAndStatusIn(
                userId, start, type, List.of(TimesheetStatus.PENDING, TimesheetStatus.APPROVED))) {
            return ApiResponse.failure("Timesheet already exists for this period", 409);
        }

        Timesheet existingDraft = timesheetRepository
                .findTopByUserIdAndStartDateAndEndDateAndTimesheetTypeAndStatusOrderByIdDesc(
                        userId, start, end, type, TimesheetStatus.DRAFT)
                .orElse(null);

        Long excludeTsId = existingDraft != null ? existingDraft.getId() : null;
        String validationError = validateEntries(req.getEntries(), userId, excludeTsId, false);
        if (validationError != null) {
            return ApiResponse.failure(validationError, 400);
        }

        String userName = fetchFullName(userId, getCurrentUsername());
        double totalHours = calculateTotalHours(req.getEntries());

        try {
            Timesheet ts = existingDraft != null ? existingDraft : new Timesheet();
            ts.setUserId(userId);
            ts.setEmployeeName(userName);
            ts.setProjectName(req.getProjectName() != null ? req.getProjectName() : req.getProjectId());
            ts.setProjectId(req.getProjectId());
            ts.setJob(req.getJob());
            ts.setWorkItem(req.getWorkItem());
            ts.setStartDate(start);
            ts.setEndDate(end);
            ts.setTimesheetType(type);
            ts.setTotalHours(totalHours);
            ts.setStatus(TimesheetStatus.PENDING);
            ts.setEditable(false);
            ts.setRejectionReason(null);
            ts.setRejectedBy(null);
            ts.setRejectedAt(null);

            ts = timesheetRepository.save(ts);

            if (existingDraft != null) {
                timesheetEntryRepository.deleteByTimesheetId(ts.getId());
            }

            saveEntriesForTimesheet(req.getEntries(), ts, userId);
            sendSubmitEmail(ts, start, end);

        } catch (DataIntegrityViolationException ex) {
            return ApiResponse.failure("Timesheet already submitted for this period", 409);
        } catch (Exception ex) {
            return ApiResponse.failure("Unable to save timesheet", 500);
        }

        return ApiResponse.success("Timesheet raised successfully", null, 200);
    }

    @Override
    @Transactional
    public ApiResponse<TimesheetResponse> getTimesheet(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            TimesheetType timesheetType
    ) {
        if (startDate == null) {
            return ApiResponse.failure("startDate is required", 400);
        }

        LocalDate[] range = timesheetType != null
                ? normalizeDateRange(startDate, endDate, timesheetType)
                : new LocalDate[]{startDate, endDate != null ? endDate : startDate};

        LocalDate start = range[0];
        LocalDate end = range[1];

        List<LocalDate> lockedDays = timesheetEntryRepository.findLockedDatesForUserInRange(
                userId, start, end, List.of(TimesheetStatus.PENDING, TimesheetStatus.APPROVED));

        List<Timesheet> candidates = timesheetType != null
                ? timesheetRepository.findByUserIdAndStartDateAndEndDateAndTimesheetTypeOrderByIdDesc(
                        userId, start, end, timesheetType)
                : timesheetRepository.findByUserIdAndStartDateAndEndDateOrderByIdDesc(
                        userId, start, end);

        Timesheet ts = pickBestTimesheet(candidates);

        if (ts == null) {
            return ApiResponse.success(
                    "No timesheet found for this period",
                    emptyTimesheetResponse(userId, start, end, timesheetType, lockedDays),
                    200
            );
        }

        List<TimesheetEntry> entries = timesheetEntryRepository.findByTimesheetIdOrderByWorkDateAsc(ts.getId());
        return ApiResponse.success(
                "Timesheet fetched successfully",
                buildTimesheetResponse(ts, entries, lockedDays, start, end),
                200
        );
    }

    // HISTORY
    @Override
    @Transactional
    public ApiResponse<List<TimesheetHistoryResponse>> getTimesheetHistory(Long userId) {
        List<Timesheet> list = timesheetRepository.findByUserIdOrderByIdDesc(userId);
        return ApiResponse.success(
                "Timesheet history fetched",
                list.stream().map(this::mapToHistory).toList(),
                200
        );
    }

    @Override
    @Transactional
    public ApiResponse<List<TimesheetHistoryResponse>> getAllTimesheetHistory() {
        List<Timesheet> list = timesheetRepository.findByStatusNotOrderByIdDesc(TimesheetStatus.DRAFT);
        return ApiResponse.success(
                "All timesheets fetched",
                list.stream().map(this::mapToHistory).toList(),
                200
        );
    }

    @Transactional
    public ApiResponse<TimesheetDetailsResponse> getTimesheetDetails(
            Long timesheetId, Long managerUserId) {

        Timesheet ts = timesheetRepository.findById(timesheetId).orElse(null);

        if (ts == null) {
            return ApiResponse.failure("Timesheet not found", 404);
        }

        List<TimesheetEntry> dailyEntries =
                timesheetEntryRepository.findByTimesheetId(timesheetId);

        List<TimesheetDetailsResponse.DailyEntry> entries =
                dailyEntries.stream()
                        .map(entry -> TimesheetDetailsResponse.DailyEntry.builder()
                                .workDate(entry.getWorkDate())
                                .hoursWorked(entry.getHoursWorked())
                                .projectName(entry.getProjectName())
                                .job(ts.getJob() != null ? ts.getJob().name() : null)
                                .workItem(entry.getWorkItem())
                                .description(entry.getDescription())
                                .build())
                        .toList();

        TimesheetDetailsResponse details = TimesheetDetailsResponse.builder()
                .id(ts.getId())
                .employeeId(ts.getUserId())
                .employeeName(ts.getEmployeeName())
                .projectName(ts.getProjectName())
                .job(ts.getJob() != null ? ts.getJob().toString() : null)
                .type(ts.getTimesheetType() != null
                        ? ts.getTimesheetType().toString() : null)
                .status(ts.getStatus() != null
                        ? ts.getStatus().toString() : null)
                .startDate(ts.getStartDate())
                .endDate(ts.getEndDate())
                .totalHours(ts.getTotalHours())
                .entries(entries)
                .build();

        return ApiResponse.success("Timesheet details fetched", details, 200);
    }

    // =========================
    // APPROVAL FLOW
    // =========================
    @Override
    @Transactional
    public ApiResponse<Void> approveTimesheet(Long timesheetId, Long approverUserId) {
        Timesheet ts = timesheetRepository.findById(timesheetId).orElse(null);
        if (ts == null) return ApiResponse.failure("Timesheet not found", 404);

        ts.setStatus(TimesheetStatus.APPROVED);
        ts.setEditable(false);
        timesheetRepository.save(ts);

        try {
            Map<String, Object> employee = authClient.getUserById(ts.getUserId());
            if (employee != null && employee.get("email") != null) {
                producer.sendNotification(NotificationEvent.builder()
                        .to(employee.get("email").toString())
                        .subject("Timesheet Approved")
                        .body(String.format("Your Timesheet for %s to %s has been approved.", ts.getStartDate(),
                                ts.getEndDate()))
                        .build());
            }
        } catch (Exception e) {
            System.out.println("failed to send approval email: " + e.getMessage());
        }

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

        if (reason == null || reason.isEmpty()) {
            return ApiResponse.failure("Rejection reason is mandatory", 404);
        }

        ts.setStatus(TimesheetStatus.REJECTED);
        ts.setEditable(true);
        ts.setRejectionReason(reason);
        timesheetRepository.save(ts);

        try {
            Map<String, Object> employee = authClient.getUserById(ts.getUserId());
            if (employee != null && employee.get("email") != null) {
                producer.sendNotification(NotificationEvent.builder()
                        .to(employee.get("email").toString())
                        .subject("Timesheet Rejected")
                        .body(String.format("Your timesheet for %s to %s has been rejected. Reason: %s",
                                ts.getStartDate(), ts.getEndDate(), reason))
                        .build());
            }
        } catch (Exception e) {
            System.err.println("Failed to send rejection email: " + e.getMessage());
        }

        return ApiResponse.success("Timesheet rejected", null, 200);
    }

    private TimesheetHistoryResponse mapToHistory(Timesheet t) {
        String empName = t.getEmployeeName();
        if (empName == null || empName.isBlank() || empName.contains("@") || empName.startsWith("Employee #")) {
            empName = fetchFullName(t.getUserId(), "Employee #" + t.getUserId());
        }

        return TimesheetHistoryResponse.builder()
                .id(t.getId())
                .userId(t.getUserId())
                .employeeName(empName)
                .projectName(t.getProjectName())
                .startDate(t.getStartDate())
                .endDate(t.getEndDate())
                .totalHours(t.getTotalHours())
                .timesheetType(t.getTimesheetType())
                .status(t.getStatus().toString())
                .rejectionReason(t.getRejectionReason())
                .build();
    }

    // ========================================================
    // EMAIL FEIGN CLIENT HELPER METHOD
    // ========================================================
    private String fetchFullName(Long userId, String fallback) {
        if (userId == null) return fallback;
        try {
            Map<String, Object> response = authClient.getUserById(userId);
            if (response == null) return fallback;

            Map<String, Object> user = response;
            if (response.get("data") instanceof Map<?, ?> dataMap) {
                user = (Map<String, Object>) dataMap;
            }

            String first = user.get("firstName") != null ? user.get("firstName").toString().trim() : "";
            String last = user.get("lastName") != null ? user.get("lastName").toString().trim() : "";
            String fullName = (first + " " + last).trim();
            if (!fullName.isEmpty()) {
                return fullName;
            }

            Object username = user.get("username");
            if (username != null && !username.toString().isBlank() && !username.toString().contains("@")) {
                return username.toString().trim();
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch employee name for userId " + userId + ": " + e.getMessage());
        }
        return fallback;
    }

    private void sendSubmitEmail(Timesheet ts, LocalDate start, LocalDate end) {
        try {
            Map<String, Object> employee = authClient.getUserById(ts.getUserId());
            String empName = "Employee";
            if (employee != null) {
                String first = employee.get("firstName") != null ? employee.get("firstName").toString() : "";
                String last = employee.get("lastName") != null ? employee.get("lastName").toString() : "";
                empName = (first + " " + last).trim();
                if (empName.isEmpty()) empName = "Employee";
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
            String startStr = start.format(formatter);
            String endStr = end.format(formatter);

            String body = String.format("%s has submitted the timesheet for %s to %s (%s Hours). Please review.",
                    empName, startStr, endStr, ts.getTotalHours());

            List<Map<String, Object>> managers = authClient.getManagers();
            for (Map<String, Object> mgr : managers) {
                Object emailObj = mgr.get("email");
                if (emailObj != null) {
                    producer.sendNotification(NotificationEvent.builder()
                            .to(emailObj.toString())
                            .subject("New Timesheet Submitted")
                            .body(body)
                            .build());
                }
            }
        } catch (Exception e) {
            System.err.println("Error building submission email alert: " + e.getMessage());
        }
    }

    // HELPER METHODS
    private LocalDate[] normalizeDateRange(LocalDate startDate, LocalDate endDate, TimesheetType type) {
        if (startDate == null) return null;
        if (type == TimesheetType.WEEKLY) {
            LocalDate monday = startDate.with(DayOfWeek.MONDAY);
            return new LocalDate[]{monday, monday.plusDays(6)};
        } else if (type == TimesheetType.MONTHLY) {
            YearMonth ym = YearMonth.from(startDate);
            return new LocalDate[]{ym.atDay(1), ym.atEndOfMonth()};
        }
        return new LocalDate[]{startDate, endDate != null ? endDate : startDate};
    }

    private String validateEntries(
            List<TimesheetEntryRequest> entries,
            Long userId,
            Long excludeTsId,
            boolean allowEmpty
    ) {
        if (entries == null || entries.isEmpty()) {
            return allowEmpty ? null : "No entries provided";
        }
        Set<LocalDate> dates = new HashSet<>();
        LocalDate today = LocalDate.now();
        for (TimesheetEntryRequest e : entries) {
            if (e == null || e.getWorkDate() == null) return "Work date is required";
            if (!dates.add(e.getWorkDate())) return "Duplicate entry for date: " + e.getWorkDate();
            if (e.getWorkDate().isAfter(today)) return "Cannot log future date: " + e.getWorkDate();
            double hours = e.getHoursWorked() != null ? e.getHoursWorked() : 0.0;
            if (hours < 0 || hours > 24) return "Hours must be between 0 and 24";

            Double existing = timesheetEntryRepository.getTotalHoursForUserOnDateExcludingTimesheet(
                    userId, e.getWorkDate(), excludeTsId);
            if (existing == null) existing = 0.0;
            if (existing + hours > 24) return "Cannot log more than 24 hours on " + e.getWorkDate();
        }
        return null;
    }

    private double calculateTotalHours(List<TimesheetEntryRequest> entries) {
        if (entries == null || entries.isEmpty()) return 0.0;
        return entries.stream()
                .mapToDouble(e -> e.getHoursWorked() != null ? e.getHoursWorked() : 0.0)
                .sum();
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof String token) {
            return util.getUsername(token);
        }
        return null;
    }

    private List<TimesheetEntry> saveEntriesForTimesheet(
            List<TimesheetEntryRequest> entries,
            Timesheet ts,
            Long userId
    ) {
        if (entries == null || entries.isEmpty()) return Collections.emptyList();
        List<TimesheetEntry> entityList = entries.stream()
                .map(e -> TimesheetEntry.builder()
                        .workDate(e.getWorkDate())
                        .hoursWorked(e.getHoursWorked() != null ? e.getHoursWorked() : 0.0)
                        .taskDescription(e.getTaskDescription())
                        .description(e.getTaskDescription())
                        .projectName(ts.getProjectName())
                        .workItem(ts.getWorkItem())
                        .userId(userId)
                        .timesheet(ts)
                        .build())
                .toList();
        return timesheetEntryRepository.saveAll(entityList);
    }

    private Timesheet pickBestTimesheet(List<Timesheet> candidates) {
        if (candidates == null || candidates.isEmpty()) return null;
        for (TimesheetStatus status : List.of(
                TimesheetStatus.APPROVED, TimesheetStatus.PENDING, TimesheetStatus.DRAFT, TimesheetStatus.REJECTED)) {
            for (Timesheet ts : candidates) {
                if (ts.getStatus() == status) return ts;
            }
        }
        return candidates.get(0);
    }

    private TimesheetResponse buildTimesheetResponse(
            Timesheet ts,
            List<TimesheetEntry> entries,
            List<LocalDate> lockedDays,
            LocalDate start,
            LocalDate end
    ) {
        List<TimesheetEntryResponse> entryDtos = entries == null
                ? Collections.emptyList()
                : entries.stream()
                .map(e -> TimesheetEntryResponse.builder()
                        .id(e.getId())
                        .workDate(e.getWorkDate())
                        .hoursWorked(e.getHoursWorked())
                        .taskDescription(e.getTaskDescription() != null ? e.getTaskDescription() : e.getDescription())
                        .build())
                .toList();

        return TimesheetResponse.builder()
                .id(ts.getId())
                .userId(ts.getUserId())
                .startDate(ts.getStartDate() != null ? ts.getStartDate() : start)
                .endDate(ts.getEndDate() != null ? ts.getEndDate() : end)
                .totalHours(ts.getTotalHours())
                .status(ts.getStatus() != null ? ts.getStatus().name() : null)
                .rejectionReason(ts.getRejectionReason())
                .job(ts.getJob() != null ? ts.getJob().name() : null)
                .workItem(ts.getWorkItem())
                .timesheetType(ts.getTimesheetType() != null ? ts.getTimesheetType().name() : null)
                .editable(ts.isEditable())
                .projectId(ts.getProjectId())
                .projectName(ts.getProjectName())
                .lockedDays(lockedDays != null ? lockedDays : Collections.emptyList())
                .entries(entryDtos)
                .build();
    }

    private TimesheetResponse emptyTimesheetResponse(
            Long userId,
            LocalDate start,
            LocalDate end,
            TimesheetType type,
            List<LocalDate> lockedDays
    ) {
        return TimesheetResponse.builder()
                .userId(userId)
                .startDate(start)
                .endDate(end)
                .totalHours(0.0)
                .timesheetType(type != null ? type.name() : null)
                .editable(true)
                .lockedDays(lockedDays != null ? lockedDays : Collections.emptyList())
                .entries(Collections.emptyList())
                .build();
    }
}