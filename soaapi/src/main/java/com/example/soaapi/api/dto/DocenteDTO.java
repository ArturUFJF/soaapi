package com.example.soaapi.api.dto;

import com.example.soaapi.model.entity.Docente;
import com.example.soaapi.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocenteDTO {

    private Long id;
    private String nome;
    private String email;
    private String cpf;
    private String senha;
    private String senhaRepeticao;
    private Role tipo;

    private Long idUniversidade;

    public static DocenteDTO create(Docente docente) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(docente, DocenteDTO.class);
    }
}
