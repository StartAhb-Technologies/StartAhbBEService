package com.startahb.crm.tracking.service.impl;




import com.startahb.crm.tracking.client.AuthClient;
import com.startahb.crm.tracking.dto.NotificationEvent;
import com.startahb.crm.tracking.dto.request.TimesheetEntryRequest;
import com.startahb.crm.tracking.dto.request.TimesheetRequest;
import com.startahb.crm.tracking.dto.response.ApiResponse;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class TimesheetServiceImpl implements TimesheetService {

    private final TimesheetEntryRepository timesheetEntryRepository;
    private final TimesheetRepository timesheetRepository;
    private final AuthClient  authClient;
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

    // CREATE / UPDATE TIMESHEET
    @Override
    @Transactional
    public ApiResponse<Void> logTimeSheet(TimesheetRequest req, Long userId) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String token = (String) authentication.getCredentials();
        String userName = util.getUsername(token);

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

//        if (timesheetRepository.existsByUserIdAndStartDate(userId, start)) {
//            return ApiResponse.failure("Timesheet already exists for this period", 409);
//        }

        // <-- CHANGE 1: Sirf PENDING ya APPROVED hone par hi 409 block hoga; REJECTED par resubmit allow hai
        if (timesheetRepository.existsByUserIdAndStartDateAndStatusIn(
                userId, start, List.of(TimesheetStatus.PENDING, TimesheetStatus.APPROVED))) {
            return ApiResponse.failure("Timesheet already exists for this period", 409);
        }

//        Timesheet existing =
//                timesheetRepository.findByUserIdAndStartDateAndEndDate(
//                        userId, start, end);

        List<TimesheetEntry> entries = req.getEntries().stream()
                .map(e -> TimesheetEntry.builder()
                        .workDate(e.getWorkDate())
                        .hoursWorked(e.getHoursWorked())
                        .userId(userId)
                        .build())
                .toList();

//        try {
//            Timesheet ts;
//
//            if (existing != null) {
//                existing.setEmployeeName(userName);
//                existing.setProjectName(req.getProjectName() != null ? req.getProjectName() : req.getProjectId());
//                existing.setJob(req.getJob());
//                existing.setProjectId(req.getProjectId());
//                existing.setTotalHours(
//                        req.getEntries().stream()
//                                .mapToDouble(TimesheetEntryRequest::getHoursWorked)
//                                .sum());
//                existing.setTimesheetType(req.getTimesheetType());
//                existing.setStatus(TimesheetStatus.PENDING);
//                existing.setEditable(false);
//
//                ts = timesheetRepository.save(existing);
//
//                timesheetEntryRepository.deleteByTimesheetId(ts.getId());
////                timesheetEntryRepository.flush();
//            } else {
//                ts = Timesheet.builder()
//                        .userId(userId)
//                        .employeeName(userName)
//                        .projectName(req.getProjectName() != null ? req.getProjectName() : req.getProjectId())
//                        .startDate(start)
//                        .endDate(end)
//                        .timesheetType(req.getTimesheetType())
//                        .job(req.getJob())
//                        .projectId(req.getProjectId())
//                        .totalHours(
//                                req.getEntries().stream()
//                                        .mapToDouble(TimesheetEntryRequest::getHoursWorked)
//                                        .sum())
//                        .status(TimesheetStatus.PENDING)
//                        .editable(false)
//                        .build();
//
//                ts = timesheetRepository.save(ts);
//            }
//
//            for (TimesheetEntry entry : entries) {
//                entry.setTimesheet(ts);
//            }
//            timesheetEntryRepository.saveAll(entries);
//
//            //Trigger submit email Notification
//            sendSubmitEmail(ts , start , end);
        try{


            // <-- CHANGE 2: Removed the `if (existing != null)` block that used to overwrite the old REJECTED row
// Now every resubmit always creates a NEW PENDING row, and the old REJECTED row is preserved
            Timesheet ts = Timesheet.builder()
                    .userId(userId)
                    .employeeName(userName)
                    .projectName(req.getProjectName() != null ? req.getProjectName() : req.getProjectId())
                    .startDate(start)
                    .endDate(end)
                    .timesheetType(req.getTimesheetType())
                    .job(req.getJob())
                    .projectId(req.getProjectId())
                    .totalHours(
                            req.getEntries().stream()
                                    .mapToDouble(TimesheetEntryRequest::getHoursWorked)
                                    .sum())
                    .status(TimesheetStatus.PENDING)
                    .editable(false)
                    .build();

            ts = timesheetRepository.save(ts);

            for (TimesheetEntry entry : entries) {
                entry.setTimesheet(ts);
            }
            timesheetEntryRepository.saveAll(entries);

            //Trigger submit email Notification
            sendSubmitEmail(ts, start, end);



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

        ts.setStatus(TimesheetStatus.APPROVED);
        ts.setEditable(false);
        timesheetRepository.save(ts);

        // Send email notification via NotificationProducer
        try{
            Map<String , Object> employee = authClient.getUserById(ts.getUserId());
            if(employee != null && employee.get("email") != null){
                producer.sendNotification(NotificationEvent.builder()
                        .to(employee.get("email").toString())
                        .subject("Timesheet Approved")
                        .body(String.format("Your Timesheet for %s to %s has been approved.",ts.getStartDate(),
                                ts.getEndDate()))
                        .build());
            }
        }catch(Exception e){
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

        if(reason == null || reason.isEmpty()){
            return ApiResponse.failure("Rejection reason is mandatory", 404);
        }

        // here I have update user Data
        String rejectedByName = null;

        try {
            Map<String, Object> response  = authClient.getUserById(approverUserId);
            System.out.println("approverUserId = " + approverUserId + ", adminData = " + response);

            // <-- fetch details from the data
            Map<String, Object> adminData = response;
            if (response != null && response.get("data") instanceof Map<?, ?> dataMap) {
                adminData = (Map<String, Object>) dataMap;
            }

            if (adminData != null) {
                String first = adminData.get("firstName") != null ? adminData.get("firstName").toString() : "";
                String last = adminData.get("lastName") != null ? adminData.get("lastName").toString() : "";
                rejectedByName = (first + " " + last).trim();

                //(Optional safety)
                if (rejectedByName.isEmpty() && adminData.get("name") != null) {
                    rejectedByName = adminData.get("name").toString();
                }

                if (rejectedByName.isEmpty() && adminData.get("username") != null) {
                    rejectedByName = adminData.get("username").toString();
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch approver details: " + e.getMessage());
        }

        if (rejectedByName == null || rejectedByName.isEmpty()) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getCredentials() instanceof String token) {
                rejectedByName = util.getUsername(token);
            }
        }


        ts.setStatus(TimesheetStatus.REJECTED);
        ts.setEditable(true);
        ts.setRejectionReason(reason);
        ts.setRejectedBy(rejectedByName);
        ts.setRejectedAt(LocalDateTime.now());
        timesheetRepository.save(ts);

        // Send email notification via NotificationProducer
        try {
            Map<String, Object> employee = authClient.getUserById(ts.getUserId());
            if (employee != null && employee.get("email") != null) {
                producer.sendNotification(NotificationEvent.builder()
                        .to(employee.get("email").toString())
                        .subject("Timesheet Rejected")
                        .body(String.format("Your timesheet for %s to %s has been rejected. Reason: %s", ts.getStartDate(), ts.getEndDate(), reason))  // ✅ NEW
                        .build());
            }
        } catch (Exception e) {
            System.err.println("Failed to send rejection email: " + e.getMessage());
        }

        return ApiResponse.success("Timesheet rejected", null, 200);
    }

    private TimesheetHistoryResponse mapToHistory(Timesheet t) {
        String empName = t.getEmployeeName();
        // Smart Fallback for existing DB rows where employeeName was null:
        if (empName == null && t.getUserId() != null) {
            try {
                Map<String, Object> user = authClient.getUserById(t.getUserId());
                if (user != null) {
                    empName = (String) user.getOrDefault("username", user.get("email"));
                }
            } catch (Exception e) {
                empName = "Employee #" + t.getUserId();
            }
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
                .rejectedBy(t.getRejectedBy())
                .rejectedAt(t.getRejectedAt())
                .build();
    }

    // ========================================================
    // EMAIL FEIGN CLIENT HELPER METHOD
    // ========================================================

    private void sendSubmitEmail(Timesheet ts, LocalDate start, LocalDate end) {
        try {
            // Retrieve employee details dynamically via FeignClient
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

            // Retrieve managers list dynamically via FeignClient (ROLE_ADMIN)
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
}
