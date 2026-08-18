package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.CreateTicketRequest;
import com.example.Start_up_crm_client_service.service.HelpdeskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/helpdesk")
@RequiredArgsConstructor
public class HelpdeskController {

    private final HelpdeskService helpdeskService;

    // Create Ticket
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createTicket(@ModelAttribute CreateTicketRequest request) {
        return ResponseEntity.ok(helpdeskService.createTicket(request));
    }

    // Logged-in Employee Tickets
    @GetMapping("/my-tickets")
    public ResponseEntity<?> getMyTickets() {
        return ResponseEntity.ok(helpdeskService.getMyTickets());
    }

    // Ticket Details
    @GetMapping("/{ticketId}")
    public ResponseEntity<?> getTicket(@PathVariable String ticketId) {
        return ResponseEntity.ok(helpdeskService.getTicketById(ticketId));
    }

    // Dashboard Statistics
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(helpdeskService.getStats());
    }
}