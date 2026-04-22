package com.example.Ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;



@Entity
@Table(name = "customers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String phoneNumber;

    // One-to-one link to Users for auth
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;
}