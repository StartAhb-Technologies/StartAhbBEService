package com.startahb.crm.tracking.service;

import com.startahb.crm.tracking.dto.response.CheckInResponse;
import com.startahb.crm.tracking.dto.response.StatusResponse;

public interface CheckInService {
    CheckInResponse checkIn(String userId);

    StatusResponse getStatus(String userId);

}
