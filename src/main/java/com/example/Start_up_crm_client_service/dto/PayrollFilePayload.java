package com.example.Start_up_crm_client_service.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

import org.springframework.core.io.Resource;

@Getter
@AllArgsConstructor
public class PayrollFilePayload
{
    private final Resource resource;
    private final String contentType;
    private final String originalFileName;
    private final Long fileSize;


}
