package com.startahb.crm.employee.service.impl;

import com.startahb.crm.employee.entity.Employee;
import com.startahb.crm.employee.repository.EmployeeRepository;
import com.startahb.crm.employee.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final EmployeeRepository employeeRepository;
    private final JavaMailSender mailSender;

    @Override
    public void sendRegistrationSuccessMail(String email) {

        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employee not found with email: " + email));
        // Generate domain mail
        String formattedName = employee.getName().toLowerCase().replaceAll("\\s+", "");
        String formattedOrganization = employee.getOrganizationName().toLowerCase().replaceAll("\\s+", "");

        String domainMail = formattedName + "@" + formattedOrganization + ".com";

        // Create email message
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Registration Successful - organization Domain Mail Created");
        message.setText(
                "Dear " + employee.getName() + ",\n\n" +
                        "Welcome to StartAhb CRM!\n\n" +
                        "Your registration has been successfully completed.\n\n" +
                        "Your organization domain email is:\n" +
                        domainMail + "\n\n" +
                        "For security reasons, we strongly recommend that you change your password immediately after your first login.\n\n" +
                        "You can login and update your password using the link below:\n" +
                        "http://startahb.com/login-main\n\n" +
                        "If you did not request this registration, please contact your administrator immediately.\n\n" +
                        "Thank You,\n" +
                        "StartAhb CRM Team"
        );
        mailSender.send(message);
    }
}