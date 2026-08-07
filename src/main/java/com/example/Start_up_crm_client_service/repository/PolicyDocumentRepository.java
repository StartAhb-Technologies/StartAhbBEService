package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.PolicyDocument;
import com.example.Start_up_crm_client_service.entity.PolicyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolicyDocumentRepository extends JpaRepository<PolicyDocument, Long> {

    // Employees only ever see PUBLISHED documents, grouped/sorted by category then title.
    List<PolicyDocument> findByStatusOrderByCategoryAscTitleAsc(PolicyStatus status);

    // HR / Admin management view — all documents regardless of status.
    List<PolicyDocument> findAllByOrderByCategoryAscTitleAsc();
}
