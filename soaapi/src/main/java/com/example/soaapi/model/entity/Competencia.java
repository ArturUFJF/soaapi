package com.example.soaapi.model.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data

public class Competencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nome; // Ex: "Java", "Python", "Spring Boot"
}
