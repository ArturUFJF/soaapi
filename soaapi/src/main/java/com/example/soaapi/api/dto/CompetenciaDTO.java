package com.example.soaapi.api.dto;

import com.example.soaapi.model.entity.Competencia;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompetenciaDTO {

    private Long id;
    private String nome;

    public static CompetenciaDTO create(Competencia competencia) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(competencia, CompetenciaDTO.class);
    }
}
