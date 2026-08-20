package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="employee_card")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private long employeeId;
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] photoDocument;
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] signatureDocument;
}
