package com.example.startahb_chat_service.repository;

import com.example.startahb_chat_service.entity.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MeetingRepository extends JpaRepository<Meeting, String>
{
    List<Meeting> findByParticipantEmail(String participantEmail);
    List<Meeting> findByHostEmailOrParticipantEmail(String hostEmail, String participantEmail);
}
