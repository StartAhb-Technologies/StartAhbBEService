package com.startahb.crm.tracking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CheckInResponse {
    private String user_id;
    private String status;
    private String check_in_time;
}

