package com.startahb.crm.employee.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateManagerRequest {
    @NotNull(message = "managerId is required")
    private Long managerId;
}