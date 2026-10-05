package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.BasicInformation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BasicInformationRepository
        extends JpaRepository<BasicInformation,Long>{

    Optional<BasicInformation> findByEmployeeCode(
            String employeeCode
    );

    Optional<BasicInformation> findByUserId(Long uerId);

    Optional<BasicInformation> findByWorkEmail(
            String workEmail
    );

    boolean existsByEmployeeCode(
            String employeeCode
    );

    boolean existsByWorkEmail(
            String workEmail
    );

    List<BasicInformation> findByClientCodeAndCompanyName(
            String clientCode,
            String companyName
    );

}