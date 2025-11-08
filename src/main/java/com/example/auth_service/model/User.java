package com.example.auth_service.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String password; // encrypted
    private String name;
    private String provider; // "LOCAL" or "GOOGLE"
    private String pictureUrl;
}
