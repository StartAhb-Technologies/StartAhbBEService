package com.startahb.crm.tracking.service;

import com.startahb.crm.tracking.dto.response.*;
import com.startahb.crm.tracking.entity.Attendance;
import com.startahb.crm.tracking.entity.CheckOut;
import com.startahb.crm.tracking.repository.AttendanceRepository;
import com.startahb.crm.tracking.repository.CheckOutRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
                totalTime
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
            } else {
                Attendance a =
                        attendanceRepository
                                .findByUserIdAndDate(userId, date.toString())
                                .orElse(null);

                r.put("attendance_status", a != null ? a.getAttendance_status() : "Absent");
                r.put("total_hours_time", a != null ? a.getTotalHoursTime() : "00:00:00");
            }

            data.add(r);
        }
        return data;
    }
}
