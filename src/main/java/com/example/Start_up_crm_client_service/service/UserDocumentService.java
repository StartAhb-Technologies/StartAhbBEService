package com.example.Start_up_crm_client_service.service;


import com.example.Start_up_crm_client_service.dto.UserDocumentResponse;
import com.example.Start_up_crm_client_service.dto.UserDocumentUpdateRequest;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface UserDocumentService
{
    List<UserDocumentResponse> getAllDocuments();
    List<UserDocumentResponse> updateMyDocuments(List<UserDocumentUpdateRequest> requests);
    UserDocumentResponse uploadDocumentFile(Long documentId, MultipartFile file) throws IOException;
    Resource downloadDocumentFile(Long documentId)throws  IOException;

}
