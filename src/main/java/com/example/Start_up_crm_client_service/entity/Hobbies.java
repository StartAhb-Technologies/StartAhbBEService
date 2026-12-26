package com.example.Start_up_crm_client_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Table(name="hobbies")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Hobbies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String hobby;
}
