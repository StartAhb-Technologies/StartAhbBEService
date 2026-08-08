package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.UserDocumentResponse;
import com.example.Start_up_crm_client_service.dto.UserDocumentUpdateRequest;
import com.example.Start_up_crm_client_service.entity.DocumentCategory;
import com.example.Start_up_crm_client_service.entity.UserDocument;
import com.example.Start_up_crm_client_service.repository.UserDocumentRepository;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDocumentServiceImpl implements UserDocumentService {

    private final String uploadDir = "uploads/documents/";
    private final UserDocumentRepository documentRepository;


    private Long getCurrentUserId()
    {
        JwtPrincipal principal = (JwtPrincipal) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        return principal.getId();

    }
    
    @Override
    public List<UserDocumentResponse> getAllDocuments() {
        Long userId = getCurrentUserId();
        List<UserDocument> docs = documentRepository.findByUserId(userId);
        if(docs.isEmpty())
        {
            docs = seedDefaultDocuments(userId);
        }
        return  docs.stream().map(this::mapToResponse).collect(Collectors.toList());

    }

    @Override
    public List<UserDocumentResponse> updateMyDocuments(List<UserDocumentUpdateRequest> requests) {
        Long UserId = getCurrentUserId();
       List<UserDocumentResponse>  updatedResponses = new ArrayList<>();
       for(UserDocumentUpdateRequest req:requests)
       {
           UserDocument doc = documentRepository.findById(req.getId())
                   .orElseThrow(()->new RuntimeException("Documentation not find with ID:"
                           +req.getId()));
           if(!doc.getUserId().equals(UserId))
           {
               throw new RuntimeException("Unauthorized edit of document");
           }
           doc.setComments(req.getComments());
           doc.setExpiryDate(req.getExpiryDate());
           documentRepository.save(doc);
           updatedResponses.add(mapToResponse(doc));

       }

        return updatedResponses;
    }

    @Override
    public UserDocumentResponse uploadDocumentFile(Long documentId, MultipartFile file) throws IOException {
        Long UserId = getCurrentUserId();
      UserDocument doc =  documentRepository.findById(documentId)
                .orElseThrow(()->new RuntimeException("Document not found with"+documentId));
      if(!doc.getUserId().equals(UserId))
      {
          throw new RuntimeException("Unauthorized file upload");
      }
      if(file==null || file.isEmpty())
      {
        throw new RuntimeException("File is Null or Empty");
      }
        Files.createDirectories(Path.of(uploadDir));
        String cleanedFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        String uniqueFileName = System.currentTimeMillis()+"_"+cleanedFileName;
        Path targetPath = Path.of(uploadDir+uniqueFileName);
        Files.copy(file.getInputStream(),targetPath, StandardCopyOption.REPLACE_EXISTING);
        doc.setFileName(uniqueFileName);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
        doc.setLastUpdated(LocalDate.now().format(formatter));
        documentRepository.save(doc);
        return mapToResponse(doc);
    }

    @Override
    public Resource downloadDocumentFile(Long documentId) throws IOException {
        UserDocument doc =  documentRepository.findById(documentId)
                .orElseThrow(()->new RuntimeException("Document not found with ID:"+documentId));
        if(doc.getFileName()==null || doc.getFileName().isEmpty())
        {
            throw new RuntimeException("No file attached to this document");
        }
       Path filePath = Path.of(uploadDir).resolve(doc.getFileName()).normalize();
        Resource resource = new UrlResource(filePath.toUri());
        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            throw new FileNotFoundException("File not found or not readable: " + doc.getFileName());
        }
    }

    private UserDocumentResponse mapToResponse(UserDocument e)
    {
        return  UserDocumentResponse.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .documentName(e.getDocumentName())
                .fileName(e.getFileName())
                .category(e.getCategory())
                .comments(e.getComments())
                .expiryDate(e.getExpiryDate())
                .lastUpdated(e.getLastUpdated())
                .build();
    }

    private List<UserDocument>seedDefaultDocuments(Long userId)
    {
        List<UserDocument> defaults = new ArrayList<>();

        defaults.add(UserDocument.builder().userId(userId)
                .documentName("Cancel Cheque").category(DocumentCategory.EMPLOYEE).build());
        defaults.add(UserDocument.builder().userId(userId)
                .documentName("Last 3 Months Salary Slip").category(DocumentCategory.EMPLOYEE).build());
        defaults.add(UserDocument.builder().userId(userId)
                .documentName("Experience Letter").category(DocumentCategory.EMPLOYEE).build());

        defaults.add(UserDocument.builder().userId(userId)
                .documentName("Aadhar Card").category(DocumentCategory.IDENTIFICATION).build());
        defaults.add(UserDocument.builder().userId(userId)
                .documentName("PAN Card").category(DocumentCategory.IDENTIFICATION).build());
        defaults.add(UserDocument.builder().userId(userId)
                .documentName("Declaration Form").category(DocumentCategory.OTHER).build());
        return documentRepository.saveAll(defaults);
    }

}
