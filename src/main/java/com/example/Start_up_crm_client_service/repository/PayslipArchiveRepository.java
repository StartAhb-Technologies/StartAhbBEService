package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.PayslipArchive;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface PayslipArchiveRepository  extends JpaRepository<PayslipArchive, Long>
{
        List<PayslipArchive>  findByEmployeeIdOrderByPayYearDescPayMonthDesc(Long employeeId);

    @Query("""
    SELECT p
    FROM PayslipArchive p
    WHERE p.employeeId = :employeeId
    ORDER BY p.payYear DESC, p.payMonth DESC
""")
    List<PayslipArchive> findPayslips(
            @Param("employeeId") Long employeeId,
            Pageable pageable
    );


}
