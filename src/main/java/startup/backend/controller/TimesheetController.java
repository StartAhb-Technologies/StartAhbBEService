package startup.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.ApiResponse;
import startup.backend.dto.timesheet.TimeSheetRequest;
import startup.backend.dto.timesheet.TimeSheetResponse;
import startup.backend.dto.timesheet.TimesheetHistoryResponse;
import startup.backend.service.TimesheetServiceImpl;
import startup.backend.util.JwtTokenUtil;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path="/timesheet")
public class TimesheetController {

    private final TimesheetServiceImpl timesheetServiceImpl;
    private final JwtTokenUtil jwtTokenUtil;

    public TimesheetController(TimesheetServiceImpl timesheetServiceImpl, JwtTokenUtil jwtTokenUtil) {
        this.timesheetServiceImpl = timesheetServiceImpl;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @PostMapping(path="/log")
    public ResponseEntity<ApiResponse<Void>> fillTimesheetEntry(@RequestBody TimeSheetRequest timesheetRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = jwtTokenUtil.getUserIdFromToken((String) auth.getCredentials());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(timesheetServiceImpl.logTimeSheet(timesheetRequest, currentUserId));
    }

    @GetMapping(path = "/view")
    public ResponseEntity<ApiResponse<TimeSheetResponse>> getTimesheet(@RequestParam("startDate") LocalDate startDate,
                                                                       @RequestParam("endDate") LocalDate endDate) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = jwtTokenUtil.getUserIdFromToken((String) auth.getCredentials());
        return ResponseEntity.status(HttpStatus.OK)
                .body(timesheetServiceImpl.getTimesheet(currentUserId, startDate, endDate));
    }

    @GetMapping(path="/history")
    public ResponseEntity<ApiResponse<List<TimesheetHistoryResponse>>> getTimesheetHistory() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = jwtTokenUtil.getUserIdFromToken((String) auth.getCredentials());
        return ResponseEntity.status(HttpStatus.OK)
                .body(timesheetServiceImpl.getTimesheetHistory(currentUserId));
    }

    @GetMapping(path="/history/all")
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

    @PostMapping("/{timesheetId}/approve")
    public ResponseEntity<ApiResponse<Void>> approveTimesheet(@PathVariable Long timesheetId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String token = (String) auth.getCredentials();
        if (!jwtTokenUtil.hasAnyRole(token, "ROLE_ADMIN", "ROLE_MGR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.failure("Only Admin/Manager can approve", 403));
        }
        Long currentUserId = jwtTokenUtil.getUserIdFromToken(token);
        return ResponseEntity.status(HttpStatus.OK)
                .body(timesheetServiceImpl.approveTimesheet(timesheetId, currentUserId));
    }

    @PostMapping("/{timesheetId}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectTimesheet(@PathVariable Long timesheetId,
                                                             @RequestParam(value = "reason", required = false) String reason) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String token = (String) auth.getCredentials();
        if (!jwtTokenUtil.hasAnyRole(token, "ROLE_ADMIN", "ROLE_MGR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.failure("Only Admin/Manager can reject", 403));
        }
        Long currentUserId = jwtTokenUtil.getUserIdFromToken(token);
        return ResponseEntity.status(HttpStatus.OK)
                .body(timesheetServiceImpl.rejectTimesheet(timesheetId, currentUserId, reason));
    }

}
