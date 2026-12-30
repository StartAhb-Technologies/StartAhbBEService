package com.startahb.crm.tracking.controller;

import com.startahb.crm.tracking.dto.request.TimesheetRequest;
import com.startahb.crm.tracking.dto.response.ApiResponse;
import com.startahb.crm.tracking.dto.response.TimesheetHistoryResponse;
import com.startahb.crm.tracking.dto.response.TimesheetResponse;
import com.startahb.crm.tracking.entity.timesheet.TimesheetType;
import com.startahb.crm.tracking.service.impl.TimesheetServiceImpl;
import com.startahb.crm.tracking.util.JwtTokenUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/timesheet")
public class TimesheetController {

    private final TimesheetServiceImpl timesheetServiceImpl;
    private final JwtTokenUtil jwtTokenUtil;

    public TimesheetController(TimesheetServiceImpl timesheetServiceImpl,
                               JwtTokenUtil jwtTokenUtil) {
        this.timesheetServiceImpl = timesheetServiceImpl;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @PostMapping(path = "/log")
    public ResponseEntity<ApiResponse<Void>> fillTimesheetEntry(
            @RequestBody TimesheetRequest timesheetRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = jwtTokenUtil.getUserIdFromToken((String) auth.getCredentials());
        ApiResponse<Void> res = timesheetServiceImpl.logTimeSheet(timesheetRequest, userId);
        HttpStatus status = res.isSuccess() ? HttpStatus.CREATED : HttpStatus.valueOf(res.getStatusCode());
        return ResponseEntity.status(status).body(res);
    }

    @GetMapping("/view")
    public ResponseEntity<ApiResponse<TimesheetResponse>> getTimesheet(
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate,
            @RequestParam(value = "timesheetType", required = false) TimesheetType timesheetType) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = jwtTokenUtil.getUserIdFromToken((String) auth.getCredentials());

        return ResponseEntity.ok(
                timesheetServiceImpl.getTimesheet(userId, startDate, endDate, timesheetType)
        );
    }


    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<TimesheetHistoryResponse>>> getTimesheetHistory() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = jwtTokenUtil.getUserIdFromToken((String) auth.getCredentials());
        return ResponseEntity.ok(timesheetServiceImpl.getTimesheetHistory(userId));
    }


    @GetMapping("/history/all")
    public ResponseEntity<ApiResponse<List<TimesheetHistoryResponse>>> getAllTimesheetHistory() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String token = (String) auth.getCredentials();

        if (!jwtTokenUtil.hasAnyRole(token, "ROLE_ADMIN", "ROLE_MGR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.failure("Only Admin/Manager can view all timesheets", 403));
        }

        return ResponseEntity.status(HttpStatus.OK)
                .body(timesheetServiceImpl.getAllTimesheetHistory());
    }
    @GetMapping("/{timesheetId}/details")
    public ResponseEntity<?> getTimesheetDetails(
            @PathVariable Long timesheetId) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String token = (String) auth.getCredentials();

        if (!jwtTokenUtil.hasAnyRole(token, "ROLE_ADMIN", "ROLE_MGR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.failure(
                            "Only Admin/Manager can view timesheet details", 403));
        }

        Long userId = jwtTokenUtil.getUserIdFromToken(token);

        return ResponseEntity.ok(
                timesheetServiceImpl.getTimesheetDetails(timesheetId, userId)
        );
    }


    @PostMapping("/{timesheetId}/approve")
    public ResponseEntity<ApiResponse<Void>> approveTimesheet(
            @PathVariable Long timesheetId) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String token = (String) auth.getCredentials();
        if(!jwtTokenUtil.hasAnyRole(token,"ROLE_ADMIN", "ROLE_MGR"))
        {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.failure("Only Admin/Manager can approve", 403));
        }
        Long userId =jwtTokenUtil.getUserIdFromToken(token);
        return ResponseEntity.status(HttpStatus.OK)
                        .body(timesheetServiceImpl.approveTimesheet(timesheetId, userId));
    }

    @PostMapping("/{timesheetId}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectTimesheet(
            @PathVariable Long timesheetId,
            @RequestParam(required = false) String reason) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String token = (String) auth.getCredentials();
        if(!jwtTokenUtil.hasAnyRole(token,"ROLE_ADMIN", "ROLE_MGR"))
        {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.failure("Only Admin/Manager can reject", 403));
        }

        Long userId = jwtTokenUtil.getUserIdFromToken(token);
        return ResponseEntity.status(HttpStatus.OK)
                        .body(timesheetServiceImpl.rejectTimesheet(timesheetId, userId, reason));
    }


    @PostMapping(path = "/draft")
    public ResponseEntity<ApiResponse<TimesheetResponse>> saveTimesheetDraft(
            @RequestBody TimesheetRequest timesheetRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = jwtTokenUtil.getUserIdFromToken((String) auth.getCredentials());
        ApiResponse<TimesheetResponse> res = timesheetServiceImpl.saveDraft(timesheetRequest, userId);
        HttpStatus status = res.isSuccess() ? HttpStatus.OK : HttpStatus.valueOf(res.getStatusCode());
        return ResponseEntity.status(status).body(res);
    }
}
