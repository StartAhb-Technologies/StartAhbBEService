package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.Dependent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface DependentRepository extends JpaRepository<Dependent, Long> {

    Optional<List<Dependent>> findByUserId(Long userId);

    @Modifying
    @Transactional
    @Query("delete from Dependent d where d.userId = :userId")
    int deleteByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("delete from Dependent d where d.userId = :userId")
    int deleteAllByUserId(@Param("userId") Long userId);
}