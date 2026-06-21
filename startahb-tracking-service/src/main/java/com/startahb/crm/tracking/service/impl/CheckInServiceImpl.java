package com.startahb.crm.tracking.service.impl;

import com.startahb.crm.tracking.dto.response.CheckInResponse;
import com.startahb.crm.tracking.dto.response.StatusResponse;
import com.startahb.crm.tracking.entity.CheckIn;
import com.startahb.crm.tracking.exception.AttendanceNotFoundException;
import com.startahb.crm.tracking.repository.CheckInRepository;
import com.startahb.crm.tracking.service.CheckInService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Transactional
public class CheckInServiceImpl implements CheckInService {

    private final CheckInRepository checkInRepository;

    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public CheckInResponse checkIn(String userId) {

        LocalDateTime checkInTime = LocalDateTime.now(ZONE_ID);

        CheckIn checkIn = new CheckIn();
        checkIn.setUserId(userId);
        checkIn.setCheckInTime(checkInTime);
        checkIn.setStatus("IN");

        checkInRepository.save(checkIn);

        return new CheckInResponse(
                userId,
                "IN",
                checkInTime.format(FORMATTER)
        );
    }

    @Override
    public StatusResponse getStatus(String userId) {
        CheckIn checkIn = checkInRepository
                .findTopByUserIdOrderByCheckInTimeDesc(userId)
                .orElseThrow(() ->
                        new AttendanceNotFoundException("No check-in record found")
                );

        Duration duration = Duration.between(
                checkIn.getCheckInTime(),
                LocalDateTime.now(ZONE_ID)
        );

        String workedTime = String.format(
                "%02d:%02d:%02d",
                duration.toHours(),
                duration.toMinutesPart(),
                duration.toSecondsPart()
        );

        return new StatusResponse(
                userId,
                checkIn.getStatus(),
                checkIn.getCheckInTime().format(FORMATTER),
                workedTime
        );
    }
}
