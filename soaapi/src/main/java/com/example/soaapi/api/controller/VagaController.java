package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.VagaDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Vaga;
import com.example.soaapi.service.VagaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/vagas")
@RequiredArgsConstructor
@CrossOrigin
public class VagaController {

    private final VagaService service;

    @GetMapping()
    public ResponseEntity get() {
        List<Vaga> vagas = service.getVagas();
        return ResponseEntity.ok(vagas.stream().map(VagaDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Vaga> vaga = service.getVagaById(id);
        if (!vaga.isPresent()) {
            return new ResponseEntity("Vaga não encontrada", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(vaga.map(VagaDTO::create));
    }

    @DeleteMapping("{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Vaga> vaga = service.getVagaById(id);
        if (!vaga.isPresent()) {
            return new ResponseEntity("Vaga não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(vaga.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}