package com.example.soaapi.model.entity;

import jakarta.persistence.Id;

import java.util.UUID;

public class Universidade {
    @Id
    private UUID ID;

    private String nome;
    private String sigla;
    private String dominio;
}
