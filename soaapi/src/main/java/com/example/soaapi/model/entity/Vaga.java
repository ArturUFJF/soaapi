package com.example.soaapi.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.swing.text.DateFormatter;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Vaga {
    @Id
    private UUID id;

    private String titulo;
    private String descricao;
    private String requisitos;
    private String dataPublicacao;
    private String dataLimite;
    private String remuneracao;
    private boolean statusVaga;

    public void editarVaga(Vaga vagaAtualizada){
        this.titulo = vagaAtualizada.titulo;
        this.descricao = vagaAtualizada.descricao;
        this.requisitos = vagaAtualizada.requisitos;
        this.dataLimite = vagaAtualizada.dataLimite;
        this.remuneracao = vagaAtualizada.remuneracao;
        this.statusVaga = vagaAtualizada.statusVaga;;
    }
}
