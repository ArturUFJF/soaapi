package com.example.soaapi.api.dto;

import com.example.soaapi.model.entity.Admin;
import com.example.soaapi.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminDTO {

    private Long id;
    private String nome;
    private String email;
    private String cpf;
    private Role tipo;
    private String senha;
    private String senhaRepeticao;

    public static AdminDTO create(Admin admin) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(admin, AdminDTO.class);
    }
}
