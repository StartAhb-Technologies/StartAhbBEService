package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.CreateTicketRequest;
import com.example.Start_up_crm_client_service.dto.TicketResponse;
import com.example.Start_up_crm_client_service.entity.HelpdeskTicket;
import com.example.Start_up_crm_client_service.entity.TicketPriority;
import com.example.Start_up_crm_client_service.entity.TicketStatus;
import com.example.Start_up_crm_client_service.repository.HelpdeskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HelpdeskServiceImpl implements HelpdeskService {

    private final HelpdeskRepository repository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public TicketResponse createTicket(CreateTicketRequest request) {

        String ticketId = "HD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        String filePath = null;

        try {

            if (request.getFile() != null && !request.getFile().isEmpty()) {

                Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                String fileName = System.currentTimeMillis() + "_"
                        + request.getFile().getOriginalFilename();

                Path destination = uploadPath.resolve(fileName);

                Files.copy(
                        request.getFile().getInputStream(),
                        destination,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );

                filePath = destination.toString();
            }

        } catch (Exception e) {
            e.printStackTrace();   // <-- prints the real error
            throw new RuntimeException(e.getMessage());
        }

        HelpdeskTicket ticket = HelpdeskTicket.builder()
                .ticketId(ticketId)
                .category(request.getCategory())
                .subject(request.getSubject())
                .description(request.getDescription())
                .attachmentUrl(filePath)
                .priority(request.getPriority() == null
                        ? TicketPriority.MEDIUM
                        : request.getPriority())
                .status(TicketStatus.OPEN)
                .createdAt(LocalDateTime.now())
                .build();

        repository.save(ticket);

        return mapToResponse(ticket);
    }

    @Override
    public List<TicketResponse> getMyTickets() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TicketResponse getTicketById(String ticketId) {

        HelpdeskTicket ticket = repository.findByTicketId(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        return mapToResponse(ticket);
    }

    @Override
    public Map<String, Long> getStats() {

        List<HelpdeskTicket> tickets = repository.findAll();

        long active = tickets.stream()
                .filter(t -> t.getStatus() == TicketStatus.OPEN
                        || t.getStatus() == TicketStatus.IN_PROGRESS)
                .count();

        long resolved = tickets.stream()
                .filter(t -> t.getStatus() == TicketStatus.RESOLVED)
                .count();

        long closed = tickets.stream()
                .filter(t -> t.getStatus() == TicketStatus.CLOSED)
                .count();

        Map<String, Long> stats = new HashMap<>();
        stats.put("active", active);
        stats.put("resolved", resolved);
        stats.put("closed", closed);

        return stats;
    }

    private TicketResponse mapToResponse(HelpdeskTicket ticket) {

        return TicketResponse.builder()
                .ticketId(ticket.getTicketId())
                .category(ticket.getCategory())
                .subject(ticket.getSubject())
                .priority(ticket.getPriority().name())
                .status(ticket.getStatus().name())
                .attachmentUrl(ticket.getAttachmentUrl())
                .createdAt(ticket.getCreatedAt())
                .build();
    }
}