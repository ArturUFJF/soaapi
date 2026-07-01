package com.example.soaapi.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Estudante extends Usuario{
    private String matricula;
    private String curso;
    private Integer periodo;
    private String linkLattes;
    private String linkGitHub;

    @ManyToOne
    private Universidade universidade;

    @ManyToMany
    @JoinTable(
            name = "estudante_competencia", // Nome da tabela intermediária
            joinColumns = @JoinColumn(name = "estudante_id"),
            inverseJoinColumns = @JoinColumn(name = "competencia_id")
    )
    private List<Competencia> competencias;
}
