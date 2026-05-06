package com.example.soaapi.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Usuario {
    @Id
    private UUID id;

    private String nome;
    private String email;
    private String senhaHash;
    private String cpf;
    private String tipo;

    public void login(String email, String nome){};

}
