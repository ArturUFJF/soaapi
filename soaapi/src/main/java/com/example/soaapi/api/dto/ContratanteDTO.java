package com.example.soaapi.api.dto;

import com.example.soaapi.model.entity.Contratante;
import com.example.soaapi.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContratanteDTO {

    private Long id;
    private String nome;
    private String email;
    private String cpf;
    private Role tipo;

    private String nomeEmpresa;
    private String cnpj;
    private String descricao;

    private String cargoRecrutador;
    private String telefoneComercial;

    private String cep;
    private String cidade;
    private String estadoUF;
    private String logradouro;
    private String numero;
    private String senha;
    private String senhaRepeticao;

    public static ContratanteDTO create(Contratante contratante) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(contratante, ContratanteDTO.class);
    }
}
