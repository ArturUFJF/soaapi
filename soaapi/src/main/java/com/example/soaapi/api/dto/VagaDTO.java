package com.example.soaapi.api.dto;

import com.example.soaapi.model.entity.Vaga;
import com.example.soaapi.model.enums.StatusVaga;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VagaDTO {

    private Long id;
    private String titulo;
    private String descricao;
    private String requisitos;
    private BigDecimal remuneracao;
    private String dataPublicacao;
    private String dataLimite;
    private StatusVaga statusVaga;
    private Long idCategoria;

    public static VagaDTO create(Vaga vaga) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(vaga, VagaDTO.class);
    }
}
