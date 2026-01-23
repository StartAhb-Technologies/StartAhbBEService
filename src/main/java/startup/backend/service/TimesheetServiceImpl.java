package startup.backend.service;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import startup.backend.dto.ApiResponse;
import startup.backend.dto.timesheet.*;
import startup.backend.entity.timesheet.*;
import startup.backend.repository.timesheet.TimesheetEntryRepository;
import startup.backend.repository.timesheet.TimesheetRepository;
import startup.backend.repository.timesheet.UserProjectsRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TimesheetServiceImpl {

    private final TimesheetEntryRepository timesheetEntryRepository;
    private final TimesheetRepository timesheetRepository;
    private final UserProjectsRepository userProjectsRepository;

    @Autowired
    public TimesheetServiceImpl(TimesheetEntryRepository timesheetEntryRepository,
                                TimesheetRepository timesheetRepository,
                                UserProjectsRepository userProjectsRepository) {
        this.timesheetEntryRepository = timesheetEntryRepository;
        this.timesheetRepository = timesheetRepository;
        this.userProjectsRepository = userProjectsRepository;
    }

    @Transactional
    public ApiResponse<Void> logTimeSheet(TimeSheetRequest req, Long userId) {
        LocalDate start = req.getStartDate();
        LocalDate end   = req.getEndDate();

        if (req.getEntries() == null || req.getEntries().isEmpty()) {
            return ApiResponse.failure("No entries provided", 400);
        }

        // normalize based on type
        if (req.getTimesheetType() == TimesheetType.WEEKLY) {
            if (start.getDayOfWeek() != DayOfWeek.MONDAY) {
                start = start.with(DayOfWeek.MONDAY);
            }
            end = start.plusDays(6);
        } else if (req.getTimesheetType() == TimesheetType.MONTHLY) {
            YearMonth ym = YearMonth.from(start);
            start = ym.atDay(1);
            end   = ym.atEndOfMonth();
        }

        // Validate entries: prevent duplicate dates in payload
        Set<LocalDate> seenDates = new HashSet<>();
        for (TimesheetEntryRequest e : req.getEntries()) {
            if (!seenDates.add(e.getWorkDate())) {
                return ApiResponse.failure("Duplicate entry for date: " + e.getWorkDate(), 400);
            }
        }

        // Validate each entry (no future date, hours range)
        LocalDate today = LocalDate.now();
        for (TimesheetEntryRequest e : req.getEntries()) {
            if (e.getWorkDate().isAfter(today)) {
                return ApiResponse.failure("Cannot submit entries for future dates: " + e.getWorkDate(), 400);
            }
            if (e.getHoursWorked() == null || e.getHoursWorked() < 0 || e.getHoursWorked() > 24) {
                return ApiResponse.failure("Enter correct timing — working hours must be between 0 and 24 per day.",
                        400);
            }
        }

        // Check existing hours per day + incoming <= 24
        Map<LocalDate, Double> toAdd = new HashMap<>();
        for (TimesheetEntryRequest e : req.getEntries()) {
            toAdd.merge(e.getWorkDate(), e.getHoursWorked(), Double::sum);
        }
        for (Map.Entry<LocalDate, Double> en : toAdd.entrySet()) {
            Double existing = timesheetEntryRepository.getTotalHoursForUserOnDate(userId, en.getKey());
            if (existing == null) existing = 0.0;
            if (existing + en.getValue() > 24.0) {
                return ApiResponse.failure("Cannot log more than 24 hours for " + en.getKey(), 400);
            }
        }

        // find existing timesheet for the period
        Timesheet existing = timesheetRepository.findByUserIdAndStartDateAndEndDate(userId, start, end);

        // map incoming entries into entity objects (not yet saved)
        List<TimesheetEntry> entries = req.getEntries().stream()
                .map(e -> TimesheetEntry.builder()
                        .workDate(e.getWorkDate())
                        .hoursWorked(e.getHoursWorked())
                        .userId(userId)
                        .build())
                .collect(Collectors.toList());

        Timesheet ts;
        try {
            if (existing != null) {
                // Update existing timesheet (resubmit)
                existing.setJob(req.getJob());
                existing.setProjectId(req.getProjectId());
                existing.setTotalHours(req.getEntries().stream().mapToDouble(TimesheetEntryRequest::getHoursWorked).sum());
                existing.setTimesheetType(req.getTimesheetType());
                existing.setStatus("pending");   // resubmitted -> pending
                existing.setEditable(false);     // lock immediately after submission
                ts = timesheetRepository.save(existing);

                // Delete old entries for the timesheet then save new ones (prevents duplicates)
                timesheetEntryRepository.deleteByTimesheetId(ts.getId());
                for (TimesheetEntry entry : entries) {
                    entry.setTimesheet(ts);
                    entry.setUserId(userId);
                }
                timesheetEntryRepository.saveAll(entries);
            } else {
                // New timesheet
                ts = Timesheet.builder()
                        .userId(userId)
                        .startDate(start)
                        .endDate(end)
                        .timesheetType(req.getTimesheetType())
                        .job(req.getJob())
                        .projectId(req.getProjectId())
                        .totalHours(req.getEntries().stream()
                                .mapToDouble(TimesheetEntryRequest::getHoursWorked).sum())
                        .status("pending")
                        .editable(false)    // lock immediately after submission
                        .build();

                ts = timesheetRepository.save(ts);

                for (TimesheetEntry entry : entries) {
                    entry.setTimesheet(ts);
                    entry.setUserId(userId);
                }
                timesheetEntryRepository.saveAll(entries);
            }
        } catch (DataIntegrityViolationException e) {
            log.error("Duplicate timesheet submission: {}", e.getMessage());
            return ApiResponse.failure("Timesheet for this period already submitted.", 409);
        } catch (Exception ex) {
            log.error("Error saving timesheet: {}", ex.getMessage(), ex);
            return ApiResponse.failure("Unable to save timesheet: " + ex.getMessage(), 500);
        }

        return ApiResponse.success("Timesheet raised successfully", null, 200);
    }

    @Transactional
    public ApiResponse<TimeSheetResponse> getTimesheet(Long userId, LocalDate startDate, LocalDate endDate) {
        Object row = timesheetRepository.getTimesheet(userId, startDate, endDate);
        List<Object[]> entries = timesheetEntryRepository.getTimesheetEntries(userId, startDate, endDate);
        if (row == null && (entries == null || entries.isEmpty())) {
            TimeSheetResponse empty = TimeSheetResponse.builder()
                    .startDate(startDate)
                    .endDate(endDate)
                    .totalHours(0.0)
                    .timesheetType(TimesheetType.WEEKLY) // or null
                    .projectDropdown(getProjectIdsOfUser(userId))
                    .jobDropDown(Arrays.stream(Job.values()).map(Job::name).toList())
                    .entries(List.of())
                    .editable(true)
                    .lockedDays(List.of())
                    .dailyHoursSummary(Map.of())
                    .build();
            return ApiResponse.success("No timesheet found for the period", empty, 200);
        }

        if (row != null) {
            Object[] ts = (Object[]) row;
            return ApiResponse.success("Timesheet entries successfully",
                    mapToTimeSheetResponse(userId, ts, entries), 200);
        }

        // fallback: entries exist but no timesheet record
        return ApiResponse.success("Timesheet entries loaded",
                mapToTimeSheetResponseFromEntries(userId, startDate, endDate, entries), 200);
    }

    private TimeSheetResponse mapToTimeSheetResponse(Long userId, Object[] timesheet, List<Object[]> timesheetEntries) {

        // timesheet array: start_date, end_date, total_hours, timesheet_type, is_editable
        boolean isEditable = true;
        if (timesheet.length > 4 && timesheet[4] != null) {
            isEditable = parseBooleanValue(timesheet[4]);
        }

        List<TimesheetEntryResponse> entryResponses = mapToTimesheetEntriesResponse(timesheetEntries);

        // Lock only the days that have entries (by default)
        Set<LocalDate> lockedDaysSet = entryResponses.stream()
                .map(TimesheetEntryResponse::getWorkDate)
                .collect(Collectors.toSet());

        LocalDate sDate = toLocalDate(timesheet[0]);
        LocalDate eDate = toLocalDate(timesheet[1]);

        // fetch full DB record to check status and 'editable' definitively
        Timesheet tsRecord = timesheetRepository.findByUserIdAndStartDateAndEndDate(userId, sDate, eDate);

        if (tsRecord != null) {
            String status = tsRecord.getStatus();
            boolean dbEditable = tsRecord.isEditable();

            // If rejected -> allow re-edit (unlock)
            if ("rejected".equalsIgnoreCase(status)) {
                lockedDaysSet.clear();
                isEditable = true;
            }

            // If approved -> lock entire range permanently
            if ("approved".equalsIgnoreCase(status)) {
                LocalDate tmp = sDate;
                while (!tmp.isAfter(eDate)) {
                    lockedDaysSet.add(tmp);
                    tmp = tmp.plusDays(1);
                }
                isEditable = false;
            }

            // If pending -> respect dbEditable (we set editable=false on submit)
            if ("pending".equalsIgnoreCase(status)) {
                isEditable = dbEditable;
                // if db says not editable, lock full range (submitted)
                if (!dbEditable) {
                    LocalDate tmp = sDate;
                    while (!tmp.isAfter(eDate)) {
                        lockedDaysSet.add(tmp);
                        tmp = tmp.plusDays(1);
                    }
                }
            }
        }

        // Daily summary map
        Map<LocalDate, Double> dailySummary = entryResponses.stream()
                .collect(Collectors.groupingBy(
                        TimesheetEntryResponse::getWorkDate,
                        Collectors.summingDouble(TimesheetEntryResponse::getHoursWorked)
                ));

        return TimeSheetResponse.builder()
                .startDate(sDate)
                .endDate(eDate)
                .totalHours(safeCastDouble(timesheet[2]))
                .timesheetType(TimesheetType.valueOf((String) timesheet[3]))
                .projectDropdown(getProjectIdsOfUser(userId))
                .jobDropDown(Arrays.stream(Job.values()).map(Job::name).toList())
                .entries(entryResponses)
                .editable(isEditable)
                .lockedDays(lockedDaysSet.stream().sorted().toList())
                .dailyHoursSummary(dailySummary)
                .build();
    }

    private TimeSheetResponse mapToTimeSheetResponseFromEntries(Long userId, LocalDate startDate, LocalDate endDate, List<Object[]> entries) {
        List<TimesheetEntryResponse> entryResponses = mapToTimesheetEntriesResponse(entries);

        Map<LocalDate, Double> dailySummary = entryResponses.stream()
                .collect(Collectors.groupingBy(
                        TimesheetEntryResponse::getWorkDate,
                        Collectors.summingDouble(TimesheetEntryResponse::getHoursWorked)
                ));

        return TimeSheetResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalHours(entryResponses.stream().mapToDouble(TimesheetEntryResponse::getHoursWorked).sum())
                .timesheetType(TimesheetType.WEEKLY)
                .projectDropdown(getProjectIdsOfUser(userId))
                .jobDropDown(Arrays.stream(Job.values()).map(Job::name).toList())
                .entries(entryResponses)
                .editable(true)
                .lockedDays(entryResponses.stream().map(TimesheetEntryResponse::getWorkDate).sorted().toList())
                .dailyHoursSummary(dailySummary)
                .build();
    }

    private Double safeCastDouble(Object obj) {
        if (obj == null) return 0.0;
        if (obj instanceof Double d) return d;
        if (obj instanceof Float f) return f.doubleValue();
        if (obj instanceof Number n) return n.doubleValue();
        return Double.parseDouble(String.valueOf(obj));
    }

    private boolean parseBooleanValue(Object obj) {
        if (obj instanceof Boolean b) return b;
        if (obj instanceof Number n) return n.intValue() != 0;
        String s = String.valueOf(obj).toLowerCase(Locale.ROOT);
        return s.equals("true") || s.equals("1") || s.equals("t") || s.equals("y");
    }

    private List<TimesheetEntryResponse> mapToTimesheetEntriesResponse(List<Object[]> timesheetEntries) {
        if (timesheetEntries == null) return List.of();
        return timesheetEntries.stream().map(entry -> {
            TimesheetEntryResponse res = new TimesheetEntryResponse();
            res.setWorkDate(toLocalDate(entry[0]));
            res.setHoursWorked(safeCastDouble(entry[1]));
            return res;
        }).toList();
    }

    private LocalDate toLocalDate(Object obj) {
        if (obj == null) return null;
        if (obj instanceof LocalDate d) return d;
        if (obj instanceof java.sql.Date d) return d.toLocalDate();
        if (obj instanceof java.sql.Timestamp ts) return ts.toLocalDateTime().toLocalDate();
        if (obj instanceof String s) return LocalDate.parse(s);
        throw new IllegalArgumentException("Unsupported type: " + obj.getClass());
    }

    @Transactional
    public ApiResponse<List<TimesheetHistoryResponse>> getTimesheetHistory(Long userId) {
        List<Timesheet> timesheet = timesheetRepository.findByUserId(userId);
        return ApiResponse.success("Timesheet requests retrieved successfully",
                mapToTimesheetHistoryResponse(timesheet), 200);
    }

    private List<TimesheetHistoryResponse> mapToTimesheetHistoryResponse(List<Timesheet> timesheets) {
        return timesheets.stream().map(t ->
                TimesheetHistoryResponse.builder()
                        .id(t.getId())
                        .startDate(t.getStartDate())
                        .endDate(t.getEndDate())
                        .totalHours(t.getTotalHours())
                        .timesheetType(t.getTimesheetType())
                        .status(t.getStatus())
                        .build()
        ).toList();
    }

    private List<String> getProjectIdsOfUser(Long userId) {
        try {
            return userProjectsRepository.getProjectIdsOfUser(userId);
        } catch (Exception ex) {
            log.warn("Could not fetch project ids for user {}: {}", userId, ex.getMessage());
            return List.of();
        }
    }

    @Transactional
    public ApiResponse<List<TimesheetHistoryResponse>> getAllTimesheetHistory() {
        List<Timesheet> timesheets = timesheetRepository.findAll();
        return ApiResponse.success("All timesheets retrieved successfully",
                mapToTimesheetHistoryResponse(timesheets), 200);
    }

    @Transactional
    public ApiResponse<Void> approveTimesheet(Long timesheetId, Long approverUserId) {
        Timesheet ts = timesheetRepository.findById(timesheetId).orElse(null);
        if (ts == null) {
            return ApiResponse.failure("Timesheet not found.", 404);
        }
        if ("approved".equalsIgnoreCase(ts.getStatus())) {
            return ApiResponse.failure("Timesheet already approved.", 409);
        }
        if ("rejected".equalsIgnoreCase(ts.getStatus())) {
            return ApiResponse.failure("Cannot approve a rejected timesheet.", 409);
        }
        ts.setStatus("approved");
        ts.setEditable(false); // lock entire timesheet once approved
        timesheetRepository.save(ts);
        return ApiResponse.success("Timesheet approved successfully", null, 200);
    }

    @Transactional
    public ApiResponse<Void> rejectTimesheet (Long timesheetId, Long approverUserId, String reason){
        Timesheet ts = timesheetRepository.findById(timesheetId).orElse(null);
        if (ts == null) {
            return ApiResponse.failure("Timesheet not found.", 404);
        }
        if ("rejected".equalsIgnoreCase(ts.getStatus())) {
            return ApiResponse.failure("Timesheet already rejected.", 409);
        }
        if ("approved".equalsIgnoreCase(ts.getStatus())) {
            return ApiResponse.failure("Cannot reject an approved timesheet.", 409);
        }
        ts.setStatus("rejected");
        ts.setEditable(true);  // rejected -> editable again
        timesheetRepository.save(ts);
        return ApiResponse.success("Timesheet rejected successfully", null, 200);
    }

}
