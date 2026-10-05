package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name="userHome")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserHome {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employeeId;
    private String firstName;
    private String lastName;
    private Long phoneNumber;
    private String email;
    private String department;
    private String designation;
    private LocalDate joiningDate;
    private String status;
}

