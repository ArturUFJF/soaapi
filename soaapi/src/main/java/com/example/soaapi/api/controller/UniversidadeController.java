package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.UniversidadeDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Universidade;
import com.example.soaapi.service.UniversidadeService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/universidades")
@RequiredArgsConstructor
@CrossOrigin
public class UniversidadeController {

    private final UniversidadeService service;

    @GetMapping()
    public ResponseEntity get() {
        List<Universidade> universidades = service.getUniversidades();
        return ResponseEntity.ok(universidades.stream().map(UniversidadeDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Universidade> universidade = service.getUniversidadeById(id);
        if (!universidade.isPresent()) {
            return new ResponseEntity("Universidade não encontrada", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(universidade.map(UniversidadeDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody UniversidadeDTO dto) {
        try {
            Universidade universidade = converter(dto);
            universidade = service.salvar(universidade);
            return new ResponseEntity(universidade, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody UniversidadeDTO dto) {
        if (!service.getUniversidadeById(id).isPresent()) {
            return new ResponseEntity("Universidade não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            Universidade universidade = converter(dto);
            universidade.setId(id);
            service.salvar(universidade);
            return ResponseEntity.ok(universidade);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Universidade> universidade = service.getUniversidadeById(id);
        if (!universidade.isPresent()) {
            return new ResponseEntity("Universidade não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(universidade.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Universidade converter(UniversidadeDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(dto, Universidade.class);
    }
}