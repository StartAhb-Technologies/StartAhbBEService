package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.UserBankDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserBankDetailsRepository extends JpaRepository<UserBankDetails, Long> {
    Optional<UserBankDetails> findByUserId(Long userId);
}
