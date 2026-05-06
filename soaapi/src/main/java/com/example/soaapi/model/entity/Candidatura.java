package com.example.soaapi.model.entity;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor


public class Candidatura {
    private UUID id;
    private String dataInsricao;
    private boolean statusCandidatura;
    private String curriculo;//mudar tipo

    public void atualizarStatus(boolean statusNovo){
        this.statusCandidatura = statusNovo;
    };

}
