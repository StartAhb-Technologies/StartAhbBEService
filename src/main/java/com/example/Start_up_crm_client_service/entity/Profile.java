package com.example.Start_up_crm_client_service.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long userId;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private String photo;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private String signature;

}
