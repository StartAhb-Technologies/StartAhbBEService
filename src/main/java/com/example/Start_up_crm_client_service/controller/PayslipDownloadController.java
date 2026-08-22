package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.ApiResponse;
import com.example.Start_up_crm_client_service.dto.PayrollDocumentResponse;
import com.example.Start_up_crm_client_service.dto.PayrollFilePayload;
import com.example.Start_up_crm_client_service.service.PayrollDocumentService;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/payroll/payslips")
@RequiredArgsConstructor
public class PayslipDownloadController {

    private final PayrollDocumentService service;

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadPayslip(
            @PathVariable Long id) {

        PayrollFilePayload payload =
                service.getPayrollForDownload(id);

        return streamFile(payload);
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ApiResponse<PayrollDocumentResponse>> uploadPayslip(@RequestParam(value = "employeeId",required = false)String employeeId,@RequestParam("file") MultipartFile file)
    {

        PayrollDocumentResponse created =
                service.uploadPayslip(employeeId, file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ApiResponse.success(
                                "Payslip uploaded successfully",
                                created,
                                201
                        )
                );
    }

    private ResponseEntity<Resource> streamFile(
            PayrollFilePayload payload) {

        String encodedFileName =
                URLEncoder.encode(
                        payload.getOriginalFileName(),
                        StandardCharsets.UTF_8
                ).replace("+", "%20");

        MediaType mediaType;

        try {

            mediaType =
                    MediaType.parseMediaType(
                            payload.getContentType());

        } catch (Exception e) {

            mediaType =
                    MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(payload.getFileSize())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + payload.getOriginalFileName()
                                + "\"; filename*=UTF-8''"
                                + encodedFileName
                )
                .body(payload.getResource());
    }
}