package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.VagaAcademicaDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Categoria;
import com.example.soaapi.model.entity.Docente;
import com.example.soaapi.model.entity.Vaga;
import com.example.soaapi.model.entity.VagaAcademica;
import com.example.soaapi.service.CategoriaService;
import com.example.soaapi.service.DocenteService;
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
@RequestMapping("/api/v1/vagas-academicas")
@RequiredArgsConstructor
@CrossOrigin
public class VagaAcademicaController {

    private final VagaService service;
    private final DocenteService docenteService;
    private final CategoriaService categoriaService;

    @GetMapping()
    public ResponseEntity<Object> get() {
        // Busca todas as vagas gerais, mas filtra só as Vagas Acadêmicas
        List<Vaga> vagasAcademicas = service.getVagas().stream()
                .filter(vaga -> vaga instanceof VagaAcademica)
                .collect(Collectors.toList());

        return ResponseEntity.ok(vagasAcademicas.stream()
                .map(vaga -> VagaAcademicaDTO.create((VagaAcademica) vaga))
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> get(@PathVariable Long id) {
        Optional<Vaga> vaga = service.getVagaById(id);

        // Verifica se a vaga existe E se ela é acadêmica
        if (vaga.isEmpty() || !(vaga.get() instanceof VagaAcademica)) {
            return new ResponseEntity<>("Vaga não encontrada", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(VagaAcademicaDTO.create((VagaAcademica) vaga.get()));
    }

    @PostMapping()
    public ResponseEntity<Object> post(@RequestBody VagaAcademicaDTO dto) {
        try {
            VagaAcademica vaga = converter(dto);
            // Salva usando o service central de Vaga
            Vaga salva = service.salvar(vaga);
            return new ResponseEntity<>(salva, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> atualizar(
            @PathVariable Long id,
            @RequestBody VagaAcademicaDTO dto,
            Authentication authentication
    ) {
        Optional<Vaga> vagaExistente = service.getVagaById(id);

        if (vagaExistente.isEmpty() || !(vagaExistente.get() instanceof VagaAcademica)) {
            return new ResponseEntity<>("Vaga não encontrada", HttpStatus.NOT_FOUND);
        }

        VagaAcademica vagaBanco = (VagaAcademica) vagaExistente.get();
        String emailLogado = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN_GERAL"));

        if (!vagaBanco.getDocente().getEmail().equals(emailLogado) && !isAdmin) {
            return new ResponseEntity<>("Você só pode editar as suas próprias vagas.", HttpStatus.FORBIDDEN);
        }

        try {
            VagaAcademica vaga = converter(dto);
            vaga.setId(id);
            // TRAVA DE SEGURANÇA
            vaga.setDocente(vagaBanco.getDocente());

            Vaga salva = service.salvar(vaga);
            return ResponseEntity.ok(salva);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> excluir(@PathVariable Long id, Authentication authentication) {
        Optional<Vaga> vagaExistente = service.getVagaById(id);

        if (vagaExistente.isEmpty() || !(vagaExistente.get() instanceof VagaAcademica)) {
            return new ResponseEntity<>("Vaga não encontrada", HttpStatus.NOT_FOUND);
        }

        VagaAcademica vagaBanco = (VagaAcademica) vagaExistente.get();
        String emailLogado = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN_GERAL"));

        if (!vagaBanco.getDocente().getEmail().equals(emailLogado) && !isAdmin) {
            return new ResponseEntity<>("Você só pode excluir as suas próprias vagas.", HttpStatus.FORBIDDEN);
        }

        try {
            service.excluir(vagaBanco);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public VagaAcademica converter(VagaAcademicaDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        VagaAcademica vaga = modelMapper.map(dto, VagaAcademica.class);

        if (dto.getIdDocente() != null) {
            Optional<Docente> docente = docenteService.getDocenteById(dto.getIdDocente());
            docente.ifPresent(vaga::setDocente);
        }
        if (dto.getIdCategoria() != null) {
            Optional<Categoria> categoria = categoriaService.getCategoriaById(dto.getIdCategoria());
            categoria.ifPresent(vaga::setCategoria);
        }
        return vaga;
    }
}