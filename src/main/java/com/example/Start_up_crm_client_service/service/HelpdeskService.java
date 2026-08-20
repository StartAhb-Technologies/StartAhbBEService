package com.example.Start_up_crm_client_service.service;

import com.example.Start_up_crm_client_service.dto.CreateTicketRequest;
import com.example.Start_up_crm_client_service.dto.TicketResponse;

import java.util.List;
import java.util.Map;

public interface HelpdeskService {

    // Create a new helpdesk ticket
    TicketResponse createTicket(CreateTicketRequest request);

    // Get tickets of the logged-in employee
    List<TicketResponse> getMyTickets();

    // Get ticket details by ticket ID
    TicketResponse getTicketById(String ticketId);

    // Get dashboard statistics
    Map<String, Long> getStats();
}