package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "user_personal")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPersonal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId; // 🔥 from JWT

    private String firstName;
    private String lastName;
    private String email;
    private String designation;
    private String phone;
    private String gender;
    private String maritalStatus;
    private String dateOfBirth;

    // ================= Identification =================

    @Column(name = "pan_number")
    private String panNumber;

    @Column(name = "aadhaar_number")
    private String aadhaarNumber;

    @Column(name = "passport_number")
    private String passportNumber;

    @Column(name = "passport_expiry_date")
    private LocalDate passportExpiryDate;

    @Column(name = "driving_license_number")
    private String drivingLicenseNumber;

    @Column(name = "driving_license_expiry_date")
    private LocalDate drivingLicenseExpiryDate;

// ================= Emergency =================

    @Column(name = "emergency_contact_name")
    private String emergencyContactName;

    @Column(name = "emergency_contact_number")
    private String emergencyContactNumber;

    @Column(name = "relationship")
    private String relationship;

    @Column(name = "isd_code")
    private String isdCode;
}
