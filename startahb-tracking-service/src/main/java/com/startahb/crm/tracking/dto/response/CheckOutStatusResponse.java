package com.startahb.crm.tracking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckOutStatusResponse {
    private String user_id;
    private String status;
    private String last_check_in;
    private String last_check_out;
    private String total_hours_today;
}
