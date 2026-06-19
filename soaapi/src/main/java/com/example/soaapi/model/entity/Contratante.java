package com.example.soaapi.model.entity;

import com.example.soaapi.model.enums.StatusContratante;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)

public class Contratante extends Usuario{
    private String nomeEmpresa;
    private String cnpj;
    private String descricao;

    // RF04/RF05: status de moderação da conta (nasce PENDENTE)
    @Enumerated(EnumType.STRING)
    private StatusContratante statusContratante;

    // Dados do Recrutador (Exigência de RF04)
    private String cargoRecrutador;
    private String telefoneComercial;

    // Dados de Localização (Mínimo viável para vagas presenciais)
    private String cep;
    private String cidade;
    private String estadoUF;
    private String logradouro;
    private String numero;
}
