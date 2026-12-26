package com.startahb.crm.employee.controller;

import com.startahb.crm.employee.dto.request.NotificationRequest;
import com.startahb.crm.employee.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<String> sendNotification(@RequestBody NotificationRequest request) {

        notificationService.sendRegistrationSuccessMail(request.getEmail());

        return ResponseEntity.ok("Registration success mail sent successfully.");
    }
}

