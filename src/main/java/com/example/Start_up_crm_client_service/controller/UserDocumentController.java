package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.UserDocumentResponse;
import com.example.Start_up_crm_client_service.dto.UserDocumentUpdateRequest;
import com.example.Start_up_crm_client_service.service.UserDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/profile/me/documents")
@RequiredArgsConstructor
//@CrossOrigin("*")
public class UserDocumentController {

    private final UserDocumentService documentService;

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<List<UserDocumentResponse>> getMyDocuments()
    {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @PutMapping
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<List<UserDocumentResponse>> updateMyDocuments(
            @RequestBody List<UserDocumentUpdateRequest> requests)
    {
        return ResponseEntity.ok(documentService.updateMyDocuments(requests));
    }

    @PostMapping("/{documentId}/upload")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<UserDocumentResponse> uploadDocumentFile(
            @PathVariable Long documentId,
            @RequestParam("file")MultipartFile file)throws IOException
    {
        return ResponseEntity.ok(documentService.uploadDocumentFile(documentId,file));
    }

    @GetMapping("/{documentId}/download")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ORG', 'ROLE_ADMIN')")
    public ResponseEntity<Resource> downloadDocumentFile(@PathVariable Long documentId)throws IOException
    {
        Resource resource = documentService.downloadDocumentFile(documentId);
        String contentType = "application/octet-stream";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"" +
                        resource.getFilename()+"\"").body(resource);
    }
}
