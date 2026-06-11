package com.example.soaapi.model.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.example.soaapi.model.enums.StatusCandidatura;

import java.time.LocalDateTime;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Candidatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime dataInscricao;

    @Enumerated(EnumType.STRING)
    private StatusCandidatura statusCandidatura; //enum

    private String curriculo;//mudar tipo

    @ManyToOne
    private Estudante estudante;

    @ManyToOne
    private Vaga vaga;
}
