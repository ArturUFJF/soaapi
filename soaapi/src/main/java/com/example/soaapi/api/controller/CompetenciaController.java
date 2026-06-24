package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.CompetenciaDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Competencia;
import com.example.soaapi.service.CompetenciaService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/competencias")
@RequiredArgsConstructor
@CrossOrigin
public class CompetenciaController {

    private final CompetenciaService service;

    @GetMapping()
    public ResponseEntity get() {
        List<Competencia> competencias = service.getCompetencias();
        return ResponseEntity.ok(competencias.stream().map(CompetenciaDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Competencia> competencia = service.getCompetenciaById(id);
        if (!competencia.isPresent()) {
            return new ResponseEntity("Competência não encontrada", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(competencia.map(CompetenciaDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody CompetenciaDTO dto) {
        try {
            Competencia competencia = converter(dto);
            competencia = service.salvar(competencia);
            return new ResponseEntity(competencia, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody CompetenciaDTO dto) {
        if (!service.getCompetenciaById(id).isPresent()) {
            return new ResponseEntity("Competência não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            Competencia competencia = converter(dto);
            competencia.setId(id);
            service.salvar(competencia);
            return ResponseEntity.ok(competencia);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Competencia> competencia = service.getCompetenciaById(id);
        if (!competencia.isPresent()) {
            return new ResponseEntity("Competência não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(competencia.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Competencia converter(CompetenciaDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(dto, Competencia.class);
    }
}