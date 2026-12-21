package com.startahb.crm.tracking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceResponse {
    private long id;
    private String userId;
    private String attendance_status;
    private String date;
    private String  total_hours_time;
    private String checkInTime;
    private String checkOutTime;

}
