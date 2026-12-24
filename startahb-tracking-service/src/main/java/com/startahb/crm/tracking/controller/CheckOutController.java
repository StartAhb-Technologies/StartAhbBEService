package com.startahb.crm.tracking.controller;

import com.startahb.crm.tracking.dto.response.*;
import com.startahb.crm.tracking.service.CheckOutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckOutController {

    private final CheckOutService checkOutService;

    @PostMapping("/checkin")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<CheckOutResponse> checkIn() {
        return ResponseEntity.ok(checkOutService.checkIn(getUserId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<CheckOutResponse> checkOut(
            @RequestParam String totalHours) {
        return ResponseEntity.ok(
                checkOutService.checkOut(getUserId(), totalHours)
        );
    }

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<CheckOutStatusResponse> status() {
        return ResponseEntity.ok(
                checkOutService.getCheckOutStatus(getUserId())
        );
    }

    @GetMapping("/weekly")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> weekly() {
        return ResponseEntity.ok(
                checkOutService.getWeeklyAttendanceData(getUserId())
        );
    }

    private String getUserId() {
        Object p = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        return (p instanceof UserDetails)
                ? ((UserDetails) p).getUsername()
                : p.toString();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN','MGR')")
    @GetMapping("/monthly")
    public ResponseEntity<List<AttendanceResponse>> getMonthlyAttendanceData(@RequestParam int year ,
                                                                             @RequestParam int month) {

        String userId = getUserId();
        return ResponseEntity.ok(checkOutService.getMonthlyAttendanceData(userId , year , month));
    }
}
