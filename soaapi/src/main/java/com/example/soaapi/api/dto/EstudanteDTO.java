package com.example.soaapi.api.dto;

import com.example.soaapi.model.entity.Competencia;
import com.example.soaapi.model.entity.Estudante;
import com.example.soaapi.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.modelmapper.ModelMapper;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstudanteDTO {

    private Long id;
    private String nome;
    private String email;
    private String cpf;
    private Role tipo;

    // Atributos de senha necessários para o cadastro
    private String senha;
    private String senhaRepeticao;

    private String matricula;
    private String curso;
    private int periodo;
    private String linkLattes;
    private String linkGitHub;

    private Long idUniversidade;
    private List<Long> idCompetencias;

    public static EstudanteDTO create(Estudante estudante) {
        ModelMapper modelMapper = new ModelMapper();
        EstudanteDTO dto = modelMapper.map(estudante, EstudanteDTO.class);

        List<Long> ids = new ArrayList<>();
        if (estudante.getCompetencias() != null) {
            for (Competencia competencia : estudante.getCompetencias()) {
                ids.add(competencia.getId());
            }
        }
        dto.idCompetencias = ids;

        // Por segurança, as senhas nunca devem ser devolvidas para o front-end
        dto.setSenha(null);
        dto.setSenhaRepeticao(null);

        return dto;
    }
}