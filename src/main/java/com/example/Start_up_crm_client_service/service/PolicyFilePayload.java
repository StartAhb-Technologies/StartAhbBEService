package com.example.Start_up_crm_client_service.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.core.io.Resource;

@Getter
@AllArgsConstructor
public class PolicyFilePayload {
    private final Resource resource;
    private final String contentType;
    private final String originalFileName;
    private final long fileSizeBytes;
}
