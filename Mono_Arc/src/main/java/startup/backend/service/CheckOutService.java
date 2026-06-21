package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import startup.backend.dto.AttendanceDto;
import startup.backend.dto.CheckOutDto;
import startup.backend.dto.CheckOutStatusDto;
import startup.backend.entity.Attendance;
import startup.backend.entity.CheckOut;
import startup.backend.repository.AttendanceRepository;
import startup.backend.repository.CheckOutRepository;
import startup.backend.repository.CheckInRepository;
import startup.backend.entity.CheckIn;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class CheckOutService {
    private final CheckOutRepository checkOutRepository;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final AttendanceRepository attendanceRepository;

    public CheckOutDto checkIn(String userId) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));
        LocalDateTime startWindow = getStartOfDayWindow(now);
        LocalDateTime endWindow = startWindow.plusDays(1).withHour(9).withMinute(25);

        if (now.isBefore(startWindow) || now.isAfter(endWindow)) {
            throw new RuntimeException("Check-in allowed only between 9:30 AM today to 9:25 AM tomorrow.");
        }

        Optional<CheckOut> existingRecordOpt = checkOutRepository
                .findTopByUserIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(userId, startWindow, endWindow);

        CheckOut record;

        if (existingRecordOpt.isPresent()) {
            record = existingRecordOpt.get();
        } else {
            record = new CheckOut();
            record.setUserId(userId);
            record.setCheckInTime(now);
            record.setTotalHours(record.getTotalHours());
        }

        record.setStatus("IN");
        checkOutRepository.save(record);

        return new CheckOutDto(
                userId,
                "IN",
                record.getCheckInTime().format(formatter),
                record.getCheckOutTime() != null ? record.getCheckOutTime().format(formatter) : null,
                record.getTotalHours()
        );
    }

    public CheckOutDto checkOut(String userId, String totalDurationFromFrontend) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));
        LocalDateTime startWindow = getStartOfDayWindow(now);
        LocalDateTime endWindow = startWindow.plusDays(1).withHour(9).withMinute(25);

        Optional<CheckOut> existing = checkOutRepository
                .findTopByUserIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(userId, startWindow, endWindow);

        if (existing.isEmpty()) {
            throw new RuntimeException("No active session found for today.");
        }

        CheckOut record = existing.get();

        if (!"IN".equals(record.getStatus())) {
            throw new RuntimeException("User is already checked out.");
        }

        record.setCheckOutTime(now);
        record.setTotalHours(totalDurationFromFrontend);
        record.setStatus("OUT");

        checkOutRepository.save(record);

        calculateAndSaveAttendance(userId);

        return new CheckOutDto(
                userId,
                "OUT",
                record.getCheckInTime().format(formatter),
                now.format(formatter),
                totalDurationFromFrontend
        );
    }

    public CheckOutStatusDto getCheckOutStatus(String userId) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));
        LocalDateTime startWindow = getStartOfDayWindow(now);
        LocalDateTime endWindow = startWindow.plusDays(1).withHour(9).withMinute(25);

        Optional<CheckOut> recordOpt = checkOutRepository
                .findTopByUserIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(userId, startWindow, endWindow);

        if (recordOpt.isPresent()) {
            CheckOut record = recordOpt.get();

            String total = record.getTotalHours();

            return new CheckOutStatusDto(
                    userId,
                    record.getStatus(),
                    record.getCheckInTime().format(formatter),
                    record.getCheckOutTime() != null ? record.getCheckOutTime().format(formatter) : null,
                    total
            );
        }

        throw new RuntimeException("No record found for today's window.");
    }


    private LocalDateTime getStartOfDayWindow(LocalDateTime now) {
        LocalDateTime today930 = now.withHour(9).withMinute(30).withSecond(0).withNano(0);
        return now.isBefore(today930) ? today930.minusDays(1) : today930;
    }

    public AttendanceDto calculateAndSaveAttendance(String userId) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        LocalDateTime start = today.atTime(9, 30);
        LocalDateTime end = start.plusDays(1).withHour(9).withMinute(25);

        List<CheckOut> checkOuts = checkOutRepository.findByUserIdAndCheckInTimeBetween(userId, start, end);

        Duration totalDuration = Duration.ZERO;
        for (CheckOut c : checkOuts) {
            if (c.getCheckOutTime() != null) {
                Duration sessionDuration = Duration.between(c.getCheckInTime(), c.getCheckOutTime());
                totalDuration = totalDuration.plus(sessionDuration);
            }
        }

        long totalSeconds = totalDuration.getSeconds();
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        String totalTimeFormatted = String.format("%02d:%02d:%02d", hours, minutes, seconds);

        String dateStr = today.toString();
        String status = totalDuration.compareTo(Duration.ofHours(8)) >= 0 ? "Present" : "Absent";

        Optional<Attendance> existingOpt = attendanceRepository.findByUserIdAndDate(userId, dateStr);
        Attendance attendance;

        if (existingOpt.isPresent()) {
            attendance = existingOpt.get();
            attendance.setAttendance_status(status);
            attendance.setTotalHoursTime(totalTimeFormatted);
        } else {
            attendance = new Attendance();
            attendance.setUserId(userId);
            attendance.setDate(dateStr);
            attendance.setAttendance_status(status);
            attendance.setTotalHoursTime(totalTimeFormatted);
        }

        attendanceRepository.save(attendance);

        return new AttendanceDto(attendance.getId(), userId, status, dateStr, totalTimeFormatted);
    }


    public List<Map<String, Object>> getWeeklyAttendanceData(String userId) {
        ZoneId zone = ZoneId.of("Asia/Kolkata");
        LocalDate today = LocalDate.now(zone);
        LocalDate sevenDaysAgo = today.minusDays(6);

        List<Map<String, Object>> weeklyData = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (int i = 0; i < 7; i++) {
            LocalDate date = sevenDaysAgo.plusDays(i);
            LocalDateTime start = date.atTime(9, 30);
            LocalDateTime end = start.plusDays(1).withHour(9).withMinute(25);

            String dayOfWeek = date.getDayOfWeek().toString();
            Map<String, Object> dayRecord = new HashMap<>();
            dayRecord.put("userId", userId);
            dayRecord.put("date", date.toString());

            if (dayOfWeek.equals("SATURDAY") || dayOfWeek.equals("SUNDAY")) {
                dayRecord.put("attendance_status", "Weekend");
                dayRecord.put("first_check_in_time", null);
                dayRecord.put("last_check_out_time", null);
                dayRecord.put("total_hours_time", "0:00");
            } else {
                Optional<Attendance> attendanceOpt = attendanceRepository.findByUserIdAndDate(userId, date.toString());
                List<CheckOut> checkOuts = checkOutRepository.findByUserIdAndCheckInTimeBetween(userId, start, end);

                LocalDateTime firstCheckIn = checkOuts.stream()
                        .map(CheckOut::getCheckInTime)
                        .min(LocalDateTime::compareTo)
                        .orElse(null);

                LocalDateTime lastCheckOut = checkOuts.stream()
                        .map(CheckOut::getCheckOutTime)
                        .filter(Objects::nonNull)
                        .max(LocalDateTime::compareTo)
                        .orElse(null);

                String formattedCheckIn = firstCheckIn != null ? firstCheckIn.format(formatter) : null;
                String formattedCheckOut = lastCheckOut != null ? lastCheckOut.format(formatter) : null;

                String totalHoursTime = attendanceOpt.map(Attendance::getTotalHoursTime).orElse("0:00");

                dayRecord.put("attendance_status", attendanceOpt.map(Attendance::getAttendance_status).orElse("Absent"));
                dayRecord.put("first_check_in_time", formattedCheckIn);
                dayRecord.put("last_check_out_time", formattedCheckOut);
                dayRecord.put("total_hours_time", totalHoursTime != null ? totalHoursTime : "0:00");
            }

            weeklyData.add(dayRecord);
        }

        return weeklyData;
    }
}