package com.example.soaapi.api.dto;

import com.example.soaapi.model.entity.Candidatura;
import com.example.soaapi.model.enums.StatusCandidatura;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandidaturaDTO {

    private Long id;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime dataInscricao;
    private StatusCandidatura statusCandidatura;
    private String curriculo;

    private Long idEstudante;
    private Long idVaga;

    public static CandidaturaDTO create(Candidatura candidatura) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(candidatura, CandidaturaDTO.class);
    }
}
