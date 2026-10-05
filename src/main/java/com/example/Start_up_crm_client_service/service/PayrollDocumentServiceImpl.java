package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.PayrollDocumentResponse;
import com.example.Start_up_crm_client_service.entity.PayrollDocument;
import com.example.Start_up_crm_client_service.exception.PayrollStorageException;
import com.example.Start_up_crm_client_service.dto.PayrollFilePayload;
import com.example.Start_up_crm_client_service.repository.PayslipDocumentRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PayrollDocumentServiceImpl implements PayrollDocumentService {

    private final PayslipDocumentRepository payslipDocumentRepository;

    @Override
    public PayrollDocumentResponse uploadPayslip(
            String employeeId,
            MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new PayrollStorageException("PDF file is required");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null || originalFileName.isBlank()) {
            throw new PayrollStorageException(
                    "Uploaded file must have a valid file name");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !contentType.equalsIgnoreCase("application/pdf")) {

            throw new PayrollStorageException(
                    "Only PDF files are allowed");
        }

        try {

            byte[] fileData = file.getBytes();

            PayrollDocument document = PayrollDocument.builder()
                    .originalFileName(originalFileName)
                    .contentType(contentType)
                    .fileSizeBytes(file.getSize())
                    .fileData(fileData)
                    .build();

            PayrollDocument saved =
                    payslipDocumentRepository.save(document);

            return mapToResponse(saved);

        } catch (IOException e) {

            throw new PayrollStorageException(
                    "Failed to read uploaded PDF", e);
        }
    }

    @Override
    public PayrollFilePayload getPayrollForDownload(Long id) {

        PayrollDocument document = fetchPayrollDocument(id);

        return buildPayload(document);
    }

    private PayrollDocument fetchPayrollDocument(Long id) {

        return payslipDocumentRepository.findById(id)
                .orElseThrow(() ->
                        new PayrollStorageException(
                                "Requested payslip was not found"));
    }

    private PayrollFilePayload buildPayload(
            PayrollDocument document) {

        byte[] fileData = document.getFileData();

        if (fileData == null || fileData.length == 0) {

            throw new PayrollStorageException(
                    "Payslip file is unavailable");
        }

        Resource resource =
                new ByteArrayResource(fileData);

        return new PayrollFilePayload(
                resource,
                document.getContentType(),
                document.getOriginalFileName(),
                document.getFileSizeBytes()
        );
    }

    private PayrollDocumentResponse mapToResponse(
            PayrollDocument document) {

        return PayrollDocumentResponse.builder()
                .id(document.getId())
                .updatedAt(document.getUpdatedAt())
                .downloadUrl(
                        "/payslips/"
                                + document.getId()
                                + "/download")
                .size(
                        formatFileSize(
                                document.getFileSizeBytes()))
                .fileType(document.getContentType())
                .build();
    }

    private String formatFileSize(Long bytes) {

        if (bytes == null || bytes <= 0) {
            return "0 KB";
        }

        double kb = bytes / 1024.0;

        if (kb < 1024) {
            return String.format(
                    Locale.ROOT,
                    "%.0f KB",
                    kb);
        }

        double mb = kb / 1024.0;

        return String.format(
                Locale.ROOT,
                "%.1f MB",
                mb);
    }
}