package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.UserDocuments;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserDocumentsRepository extends JpaRepository<UserDocuments, Long> {

    Optional<UserDocuments> findByUserId(Long userId);

}