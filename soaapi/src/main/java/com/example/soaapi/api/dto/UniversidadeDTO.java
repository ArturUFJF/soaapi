package com.example.soaapi.api.dto;

import com.example.soaapi.model.entity.Universidade;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UniversidadeDTO {

    private Long id;
    private String nome;
    private String sigla;
    private String dominio;

    public static UniversidadeDTO create(Universidade universidade) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(universidade, UniversidadeDTO.class);
    }
}
