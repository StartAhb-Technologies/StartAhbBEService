package com.example.Start_up_crm_client_service.repository;

import com.example.Start_up_crm_client_service.entity.Hobbies;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HobbiesRepository extends JpaRepository<Hobbies,Long> {
    List<Hobbies> findByUserId(Long userId);
}
