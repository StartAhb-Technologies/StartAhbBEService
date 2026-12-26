package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.UserDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.LongSupplier;

@Repository
public interface UserDocumentRepository extends JpaRepository<UserDocument,Long>
{
    List<UserDocument> findByUserId(Long userId);
}
