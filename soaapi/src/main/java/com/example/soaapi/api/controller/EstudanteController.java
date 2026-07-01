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
import org.springframework.security.core.Authentication;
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
            // Validação de preenchimento das senhas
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
    public ResponseEntity atualizar(
            @PathVariable("id") Long id,
            @RequestBody EstudanteDTO dto,
            Authentication authentication // Injeção do usuário logado
    ) {
        Optional<Estudante> existente = service.getEstudanteById(id);
        if (existente.isEmpty()) {
            return new ResponseEntity("Estudante não encontrado", HttpStatus.NOT_FOUND);
        }

        Estudante estudanteBanco = existente.get();
        String emailLogado = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN_GERAL"));

        // 1. TRAVA DE AUTORIA: Só o próprio aluno ou o Admin podem alterar os dados
        if (!estudanteBanco.getEmail().equals(emailLogado) && !isAdmin) {
            return new ResponseEntity("Você só pode editar o seu próprio perfil.", HttpStatus.FORBIDDEN);
        }

        try {
            Estudante estudante = converter(dto);
            estudante.setId(id);

            // 2. PROTEÇÃO DE E-MAIL: Impede que o usuário mude o email e quebre o próprio login
            estudante.setEmail(estudanteBanco.getEmail());

            // 3. CORREÇÃO DO BUG DA SENHA FALTANDO
            if (dto.getSenha() != null && !dto.getSenha().trim().isEmpty()) {
                if (!dto.getSenha().equals(dto.getSenhaRepeticao())) {
                    return ResponseEntity.badRequest().body("As senhas não conferem");
                }
                estudante.setSenha(passwordEncoder.encode(dto.getSenha()));
            } else {
                estudante.setSenha(estudanteBanco.getSenha());
            }

            service.salvar(estudante);
            return ResponseEntity.ok(estudante);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id, Authentication authentication) {
        Optional<Estudante> estudante = service.getEstudanteById(id);
        if (estudante.isEmpty()) {
            return new ResponseEntity("Estudante não encontrado", HttpStatus.NOT_FOUND);
        }

        Estudante estudanteBanco = estudante.get();
        String emailLogado = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN_GERAL"));

        if (!estudanteBanco.getEmail().equals(emailLogado) && !isAdmin) {
            return new ResponseEntity("Você só pode excluir o seu próprio perfil.", HttpStatus.FORBIDDEN);
        }

        try {
            service.excluir(estudanteBanco);
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Estudante converter(EstudanteDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        Estudante estudante = modelMapper.map(dto, Estudante.class);
        estudante.setTipo(com.example.soaapi.model.enums.Role.ESTUDANTE);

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