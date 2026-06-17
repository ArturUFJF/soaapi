package com.example.soaapi.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data

public class VagaMercado extends Vaga{
    @ManyToOne
    private Contratante contratante;

    @ManyToMany
    @JoinTable(
            name = "vaga_mercado_universidade",
            joinColumns = @JoinColumn(name = "vaga_mercado_id"),
            inverseJoinColumns = @JoinColumn(name = "universidade_id")
    )
    private List<Universidade> universidadesAlvo; // Olha o nome exato aqui!
}
