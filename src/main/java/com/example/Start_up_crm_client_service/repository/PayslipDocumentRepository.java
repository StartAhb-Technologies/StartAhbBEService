package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.PayrollDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PayslipDocumentRepository
        extends JpaRepository<PayrollDocument, Long> {
}