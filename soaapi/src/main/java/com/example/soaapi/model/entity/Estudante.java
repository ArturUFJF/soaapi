package com.example.soaapi.model.entity;

import java.util.List;

public class Estudante {
    private String matricula;
    private String curso;
    private int periodo;
    private List<String> competencias;
    private String linkLattes;
    private String linkGitHub;

    public void atualizarPerfil(Estudante estudanteAtualizado){
        this.matricula = estudanteAtualizado.matricula;
        this.periodo = estudanteAtualizado.periodo;
        this.curso = estudanteAtualizado.curso;
        this.competencias = estudanteAtualizado.competencias;
    }
    public Candidatura candidatar(Vaga vaga){
        return new Candidatura();
    };
    public void retirarCandidatura(Vaga vaga){};
}
