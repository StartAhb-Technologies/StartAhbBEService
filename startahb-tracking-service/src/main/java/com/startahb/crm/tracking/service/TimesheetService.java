package com.startahb.crm.tracking.service;

import com.startahb.crm.tracking.dto.request.TimesheetRequest;
import com.startahb.crm.tracking.dto.response.ApiResponse;
import com.startahb.crm.tracking.dto.response.TimesheetHistoryResponse;
import com.startahb.crm.tracking.dto.response.TimesheetResponse;
import com.startahb.crm.tracking.entity.timesheet.TimesheetType;

import java.time.LocalDate;
import java.util.List;

public interface TimesheetService {

    ApiResponse<Void> logTimeSheet(TimesheetRequest request, Long userId);

    // ADDED: Draft method
    ApiResponse<TimesheetResponse> saveDraft(TimesheetRequest request, Long userId);

    ApiResponse<TimesheetResponse> getTimesheet(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            TimesheetType timesheetType
    );

    ApiResponse<List<TimesheetHistoryResponse>> getTimesheetHistory(Long userId);

    ApiResponse<List<TimesheetHistoryResponse>> getAllTimesheetHistory();

    ApiResponse<Void> approveTimesheet(Long timesheetId, Long approverUserId);

    ApiResponse<Void> rejectTimesheet(
            Long timesheetId,
            Long approverUserId,
            String reason
    );

}
