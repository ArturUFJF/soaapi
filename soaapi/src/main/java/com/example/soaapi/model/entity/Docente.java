package com.example.soaapi.model.entity;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Docente {

    public void criarVagaAcademica(VagaAcademica vaga){};
    public void avaliarCandidato(){};
}
