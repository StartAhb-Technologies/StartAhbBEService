package com.startahb.crm.tracking.service;

import com.startahb.crm.tracking.dto.response.*;
import com.startahb.crm.tracking.entity.Attendance;
import com.startahb.crm.tracking.entity.CheckOut;
import com.startahb.crm.tracking.repository.AttendanceRepository;
import com.startahb.crm.tracking.repository.CheckOutRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Duration;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class CheckOutService {

    private final CheckOutRepository checkOutRepository;
    private final AttendanceRepository attendanceRepository;

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ================= CHECK-IN =================
    public CheckOutResponse checkIn(String userId) {

        // prevent multiple IN
        checkOutRepository
                .findTopByUserIdAndStatusOrderByCheckInTimeDesc(userId, "IN")
                .ifPresent(r -> {
                    throw new RuntimeException("User already checked in");
                });

        LocalDateTime now = LocalDateTime.now(ZONE);

        CheckOut record = new CheckOut();
        record.setUserId(userId);
        record.setCheckInTime(now);
        record.setStatus("IN");

        checkOutRepository.save(record);

        return new CheckOutResponse(
                userId,
                "IN",
                now.format(FORMATTER),
                null,
                null
        );
    }

    // ================= CHECK-OUT =================
    public CheckOutResponse checkOut(String userId, String totalHours) {

        CheckOut record = checkOutRepository
                .findTopByUserIdAndStatusOrderByCheckInTimeDesc(userId, "IN")
                .orElseThrow(() ->
                        new RuntimeException("No active check-in found")
                );

        LocalDateTime now = LocalDateTime.now(ZONE);

        record.setCheckOutTime(now);
        record.setTotalHours(totalHours);
        record.setStatus("OUT");

        checkOutRepository.save(record);

        calculateAndSaveAttendance(userId);

        return new CheckOutResponse(
                userId,
                "OUT",
                record.getCheckInTime().format(FORMATTER),
                now.format(FORMATTER),
                totalHours
        );
    }

    // ================= STATUS =================


    public CheckOutStatusResponse getCheckOutStatus(String userId) {

        Optional<CheckOut> inRecord =
                checkOutRepository.findTopByUserIdAndStatusOrderByCheckInTimeDesc(
                        userId, "IN"
                );

        if (inRecord.isPresent()) {
            CheckOut r = inRecord.get();
            return new CheckOutStatusResponse(
                    userId,
                    "IN",
                    r.getCheckInTime().format(FORMATTER),
                    null,
                    r.getTotalHours()
            );
        }

        Optional<CheckOut> outRecord =
                checkOutRepository.findTopByUserIdAndStatusOrderByCheckInTimeDesc(
                        userId, "OUT"
                );

        if (outRecord.isPresent()) {
            CheckOut r = outRecord.get();
            return new CheckOutStatusResponse(
                    userId,
                    "OUT",
                    r.getCheckInTime().format(FORMATTER),
                    r.getCheckOutTime() != null
                            ? r.getCheckOutTime().format(FORMATTER)
                            : null,
                    r.getTotalHours()
            );
        }

        // ✅ IMPORTANT: DO NOT THROW EXCEPTION
        return new CheckOutStatusResponse(
                userId,
                "NOT_CHECKED_IN",
                null,
                null,
                "00:00:00"
        );
    }


    // ================= ATTENDANCE =================
    public AttendanceResponse calculateAndSaveAttendance(String userId) {

        LocalDate today = LocalDate.now(ZONE);
        LocalDateTime start = today.atTime(9, 30);
        LocalDateTime end = start.plusDays(1).withHour(9).withMinute(25);

        List<CheckOut> sessions =
                checkOutRepository.findByUserIdAndCheckInTimeBetween(userId, start, end);

        Duration total = Duration.ZERO;
        for (CheckOut c : sessions) {
            if (c.getCheckOutTime() != null) {
                total = total.plus(
                        Duration.between(c.getCheckInTime(), c.getCheckOutTime())
                );
            }
        }

        long s = total.getSeconds();
        String totalTime =
                String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);

        String status =
                total.compareTo(Duration.ofHours(8)) >= 0 ? "Present" : "Absent";

        Attendance attendance =
                attendanceRepository
                        .findByUserIdAndDate(userId, today.toString())
                        .orElse(new Attendance());

        attendance.setUserId(userId);
        attendance.setDate(today.toString());
        attendance.setAttendance_status(status);
        attendance.setTotalHoursTime(totalTime);

        attendanceRepository.save(attendance);

        return new AttendanceResponse(
                attendance.getId(),
                userId,
                status,
                today.toString(),
                totalTime,
                null,
                null
        );
    }

    // ================= WEEKLY =================
    public List<Map<String, Object>> getWeeklyAttendanceData(String userId) {

        LocalDate today = LocalDate.now(ZONE);
        LocalDate startDate = today.minusDays(6);

        List<Map<String, Object>> data = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate date = startDate.plusDays(i);
            Map<String, Object> r = new HashMap<>();

            r.put("userId", userId);
            r.put("date", date.toString());

            if (date.getDayOfWeek() == DayOfWeek.SATURDAY ||
                    date.getDayOfWeek() == DayOfWeek.SUNDAY) {

                r.put("attendance_status", "Weekend");
                r.put("total_hours_time", "00:00:00");
                r.put("first_check_in_time", "No Check-in");
                r.put("last_check_out_time", "No Check-out");
            } else {
                Attendance a =
                        attendanceRepository
                                .findByUserIdAndDate(userId, date.toString())
                                .orElse(null);

                r.put("attendance_status", a != null ? a.getAttendance_status() : "Absent");
                r.put("total_hours_time", a != null ? a.getTotalHoursTime() : "00:00:00");

                // Fetch check-in/out sessions for this date
                List<CheckOut> sessions = checkOutRepository.findByUserIdAndCheckInTimeBetween(
                        userId, date.atStartOfDay(), date.atTime(LocalTime.MAX));
                if (sessions != null && !sessions.isEmpty()) {
                    // First check-in = earliest session's checkInTime
                    LocalDateTime firstIn = sessions.stream()
                            .map(CheckOut::getCheckInTime)
                            .filter(Objects::nonNull)
                            .min(LocalDateTime::compareTo)
                            .orElse(null);
                    r.put("first_check_in_time", firstIn != null ? firstIn.format(FORMATTER) : "No Check-in");
                    // Last check-out = latest session's checkOutTime
                    LocalDateTime lastOut = sessions.stream()
                            .map(CheckOut::getCheckOutTime)
                            .filter(Objects::nonNull)
                            .max(LocalDateTime::compareTo)
                            .orElse(null);
                    r.put("last_check_out_time", lastOut != null ? lastOut.format(FORMATTER) : "No Check-out");
                } else {
                    r.put("first_check_in_time", "No Check-in");
                    r.put("last_check_out_time", "No Check-out");
                }
            }

            data.add(r);
        }
        return data;
    }

    // ================= MONTHLY =================
    public List<AttendanceResponse> getMonthlyAttendanceData(String userId, int year, int month) {
        LocalDate start = LocalDate.of(year,month,1);
        LocalDate end = start.plusMonths(1).minusDays(1);

        //Fetch check-in/out logs from DB
        List<CheckOut> logs = checkOutRepository.
                findByUserIdAndCheckInTimeBetween(userId , start.atStartOfDay() , end.atTime(LocalTime.MAX));
        // Loop & parse hours worked
        List<AttendanceResponse> attendances = new ArrayList<>();
        for (CheckOut log : logs) {
            double hours = 0.0;
            // 1. Calculate actual elapsed hours between Check-In and Check-Out
            if (log.getCheckInTime() != null && log.getCheckOutTime() != null) {
                long seconds = Duration.between(log.getCheckInTime(), log.getCheckOutTime()).getSeconds();
                hours = seconds / 3600.0; // Convert seconds to hours
            } else {
                hours = parseHours(log.getTotalHours());
            }

            // Set Status
            LocalDate logDate = log.getCheckInTime() != null ? log.getCheckInTime().toLocalDate() : null;
            boolean isToday = logDate != null && logDate.equals(LocalDate.now(ZONE));

            String status;
            if (log.getCheckInTime() != null && log.getCheckOutTime() == null) {
                status = isToday ? "IN_PROGRESS" : "INCOMPLETE";
            } else if (hours >= 8.0) {
                status = "PRESENT";
            } else if (hours >= 4.0) {
                status = "HALF-DAY";
            } else {
                status = "ABSENT";
            }

            String checkInStr = log.getCheckInTime() != null ? log.getCheckInTime().toString() : "";
            String checkOutStr = log.getCheckOutTime() != null ? log.getCheckOutTime().toString() : "";

            attendances.add(new AttendanceResponse(
                    log.getId(),
                    String.valueOf(userId),
                    status,                        // Maps to 'attendance_status'
                    logDate != null ? logDate.toString() : "", // Maps to 'date'
                    String.valueOf(hours),         // Maps to 'total_hours_time'
                    checkInStr,
                    checkOutStr
            ));
            }
            return attendances;

    }

    private double parseHours(String totalHours) {
        if (totalHours == null || totalHours.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(totalHours.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
