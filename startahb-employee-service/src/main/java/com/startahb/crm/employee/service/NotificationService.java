package com.startahb.crm.employee.service;

import com.startahb.crm.employee.dto.request.NotificationRequest;

public interface NotificationService {

    void sendRegistrationSuccessMail(String email);
}