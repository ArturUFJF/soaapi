package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.CandidaturaDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Candidatura;
import com.example.soaapi.model.entity.Estudante;
import com.example.soaapi.model.entity.Vaga;
import com.example.soaapi.service.CandidaturaService;
import com.example.soaapi.service.EstudanteService;
import com.example.soaapi.service.VagaService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/candidaturas")
@RequiredArgsConstructor
@CrossOrigin
public class CandidaturaController {

    private final CandidaturaService service;
    private final EstudanteService estudanteService;
    private final VagaService vagaService;

    @GetMapping()
    public ResponseEntity get() {
        List<Candidatura> candidaturas = service.getCandidaturas();
        return ResponseEntity.ok(candidaturas.stream().map(CandidaturaDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Candidatura> candidatura = service.getCandidaturaById(id);
        if (!candidatura.isPresent()) {
            return new ResponseEntity("Candidatura não encontrada", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(candidatura.map(CandidaturaDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody CandidaturaDTO dto, Authentication authentication) {
        try {
            Candidatura candidatura = converter(dto);

            // Se o estudante não foi encontrado pelo ID que veio no JSON, barra antes de dar erro nulo
            if (candidatura.getEstudante() == null) {
                return ResponseEntity.badRequest().body("Estudante inválido ou não informado.");
            }

            // 1. TRAVA DE IDENTIDADE: Pega quem está logado
            String emailLogado = authentication.getName();
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN_GERAL"));

            // 2. BLOQUEIO FANTASMA: Se o e-mail logado não for o mesmo do estudante da candidatura (e não for admin)
            if (!candidatura.getEstudante().getEmail().equals(emailLogado) && !isAdmin) {
                return new ResponseEntity("Operação negada: Você só pode se candidatar para si mesmo.", HttpStatus.FORBIDDEN);
            }

            candidatura = service.salvar(candidatura);
            return new ResponseEntity(candidatura, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity retirar(@PathVariable("id") Long id, Authentication authentication) {
        Optional<Candidatura> candidatura = service.getCandidaturaById(id);

        if (!candidatura.isPresent()) {
            return new ResponseEntity("Candidatura não encontrada", HttpStatus.NOT_FOUND);
        }

        Candidatura candidaturaBanco = candidatura.get();
        String emailLogado = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN_GERAL"));

        // Bloqueia se o estudante que está tentando deletar não for o dono da candidatura (nem admin)
        if (!candidaturaBanco.getEstudante().getEmail().equals(emailLogado) && !isAdmin) {
            return new ResponseEntity("Você só pode cancelar suas próprias candidaturas.", HttpStatus.FORBIDDEN);
        }

        try {
            service.retirar(candidaturaBanco);
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Candidatura converter(CandidaturaDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        Candidatura candidatura = modelMapper.map(dto, Candidatura.class);

        if (dto.getIdEstudante() != null) {
            Optional<Estudante> estudante = estudanteService.getEstudanteById(dto.getIdEstudante());
            estudante.ifPresent(candidatura::setEstudante);
        }
        if (dto.getIdVaga() != null) {
            Optional<Vaga> vaga = vagaService.getVagaById(dto.getIdVaga());
            vaga.ifPresent(candidatura::setVaga);
        }
        return candidatura;
    }
}