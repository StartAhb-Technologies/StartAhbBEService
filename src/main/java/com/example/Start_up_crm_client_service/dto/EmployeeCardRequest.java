package com.example.Start_up_crm_client_service.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
@Data
public class EmployeeCardRequest {
    private long employeeId;
    private MultipartFile photoDocument;
    private MultipartFile signatureDocument;
}
