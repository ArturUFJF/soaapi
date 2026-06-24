package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.EstudanteDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Competencia;
import com.example.soaapi.model.entity.Estudante;
import com.example.soaapi.model.entity.Universidade;
import com.example.soaapi.service.CompetenciaService;
import com.example.soaapi.service.EstudanteService;
import com.example.soaapi.service.UniversidadeService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/estudantes")
@RequiredArgsConstructor
@CrossOrigin
public class EstudanteController {

    private final EstudanteService service;
    private final UniversidadeService universidadeService;
    private final CompetenciaService competenciaService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping()
    public ResponseEntity get() {
        List<Estudante> estudantes = service.getEstudantes();
        return ResponseEntity.ok(estudantes.stream().map(EstudanteDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Estudante> estudante = service.getEstudanteById(id);
        if (!estudante.isPresent()) {
            return new ResponseEntity("Estudante não encontrado", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(estudante.map(EstudanteDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody EstudanteDTO dto) {
        try {
            // Requer as propriedades de senha que sugeri adicionar no DTO
            if (dto.getSenha() == null || dto.getSenha().trim().equals("") ||
                    dto.getSenhaRepeticao() == null || dto.getSenhaRepeticao().trim().equals("")) {
                return ResponseEntity.badRequest().body("Senha inválida");
            }
            if (!dto.getSenha().equals(dto.getSenhaRepeticao())) {
                return ResponseEntity.badRequest().body("Senhas não conferem");
            }
            Estudante estudante = converter(dto);
            estudante.setSenha(passwordEncoder.encode(dto.getSenha()));
            estudante = service.salvar(estudante);
            return new ResponseEntity(estudante, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody EstudanteDTO dto) {
        if (!service.getEstudanteById(id).isPresent()) {
            return new ResponseEntity("Estudante não encontrado", HttpStatus.NOT_FOUND);
        }
        try {
            Estudante estudante = converter(dto);
            estudante.setId(id);
            service.salvar(estudante);
            return ResponseEntity.ok(estudante);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Estudante> estudante = service.getEstudanteById(id);
        if (!estudante.isPresent()) {
            return new ResponseEntity("Estudante não encontrado", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(estudante.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Estudante converter(EstudanteDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        Estudante estudante = modelMapper.map(dto, Estudante.class);

        if (dto.getIdUniversidade() != null) {
            Optional<Universidade> universidade = universidadeService.getUniversidadeById(dto.getIdUniversidade());
            universidade.ifPresent(estudante::setUniversidade);
        }

        if (dto.getIdCompetencias() != null && !dto.getIdCompetencias().isEmpty()) {
            List<Competencia> competencias = new ArrayList<>();
            for (Long compId : dto.getIdCompetencias()) {
                competenciaService.getCompetenciaById(compId).ifPresent(competencias::add);
            }
            estudante.setCompetencias(competencias);
        }
        return estudante;
    }
}