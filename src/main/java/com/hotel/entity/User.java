package com.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName; // Ім'я
    private String lastName;  // Прізвище
    private String email;
    private String username;
    private String password;
    private String role = "USER";
}