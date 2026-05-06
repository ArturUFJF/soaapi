package com.example.soaapi.model.entity;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Contratante {
    private String nomeEmpresa;
    private String cnpj;
    private String descricao;

    public void criarPublicacao(){}
    public void editarPublicacao(UUID id){}
    public void listarCandidatos(Vaga publicacao){}

}
