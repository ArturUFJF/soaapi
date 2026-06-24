package com.example.soaapi.api.dto;

import com.example.soaapi.model.entity.VagaMercado;
import com.example.soaapi.model.enums.StatusVaga;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VagaMercadoDTO {

    private Long id;
    private List<Long> idUniversidadesAlvo;
    private String titulo;
    private String descricao;
    private String requisitos;
    private BigDecimal remuneracao;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime dataPublicacao;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime dataLimite;

    private StatusVaga statusVaga;
    private Long idCategoria;

    private Long idContratante;

    public static VagaMercadoDTO create(VagaMercado vagaMercado) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(vagaMercado, VagaMercadoDTO.class);
    }
}
