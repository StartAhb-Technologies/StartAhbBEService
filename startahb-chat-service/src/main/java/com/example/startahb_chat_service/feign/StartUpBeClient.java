package com.example.startahb_chat_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

// "startup-crm-client-service" is registered in Eureka; url property provides local fallback if Eureka load balancer fails

@FeignClient(name = "startup-crm-client-service", url = "${startupbe.service.base-url:http://localhost:8088}")
public interface StartUpBeClient {
    @PostMapping("/api/newMeeting/meetings/{id}/status")
    void updateMeetingStatus(
            @PathVariable("id") String id,
            @RequestParam("status") String status,
            @RequestParam(value = "participantEmail", required = false) String participantEmail
    );
}