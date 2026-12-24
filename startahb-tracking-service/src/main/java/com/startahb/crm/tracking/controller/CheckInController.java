package com.startahb.crm.tracking.controller;

import com.startahb.crm.tracking.dto.response.CheckInResponse;
import com.startahb.crm.tracking.dto.response.StatusResponse;
import com.startahb.crm.tracking.service.CheckInService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/checkin")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<CheckInResponse> checkIn() {
        String userId = getCurrentUserId();
        return ResponseEntity.ok(checkInService.checkIn(userId));
    }

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<StatusResponse> getStatus() {
        String userId = getCurrentUserId();
        return ResponseEntity.ok(checkInService.getStatus(userId));
    }

    private String getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        return (principal instanceof UserDetails)
                ? ((UserDetails) principal).getUsername()
                : principal.toString();
    }
}
