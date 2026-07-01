package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.DocenteDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Docente;
import com.example.soaapi.service.DocenteService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/docentes")
@RequiredArgsConstructor
@CrossOrigin
public class DocenteController {

    private final DocenteService service;
    private final PasswordEncoder passwordEncoder;

    @GetMapping()
    public ResponseEntity get() {
        List<Docente> docentes = service.getDocentes();
        return ResponseEntity.ok(docentes.stream().map(DocenteDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Docente> docente = service.getDocenteById(id);
        if (!docente.isPresent()) {
            return new ResponseEntity("Docente não encontrado", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(docente.map(DocenteDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody DocenteDTO dto) {
        try {
            // Validação de senha
            if (dto.getSenha() == null || dto.getSenha().trim().equals("") ||
                    dto.getSenhaRepeticao() == null || dto.getSenhaRepeticao().trim().equals("")) {
                return ResponseEntity.badRequest().body("Senha inválida");
            }
            if (!dto.getSenha().equals(dto.getSenhaRepeticao())) {
                return ResponseEntity.badRequest().body("As senhas não conferem");
            }

            Docente docente = converter(dto);
            // Salva a senha já criptografada pelo BCrypt
            docente.setSenha(passwordEncoder.encode(dto.getSenha()));

            docente = service.salvar(docente);
            return new ResponseEntity(docente, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody DocenteDTO dto) {
        if (!service.getDocenteById(id).isPresent()) {
            return new ResponseEntity("Docente não encontrado", HttpStatus.NOT_FOUND);
        }
        try {
            Docente docente = converter(dto);
            docente.setId(id);

            // Regra de atualização de senha igual a do Contratante
            if (dto.getSenha() != null && !dto.getSenha().trim().isEmpty()) {
                if (!dto.getSenha().equals(dto.getSenhaRepeticao())) {
                    return ResponseEntity.badRequest().body("As senhas não conferem");
                }
                docente.setSenha(passwordEncoder.encode(dto.getSenha()));
            } else {
                Docente antigo = service.getDocenteById(id).get();
                docente.setSenha(antigo.getSenha());
            }

            service.salvar(docente);
            return ResponseEntity.ok(docente);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Docente> docente = service.getDocenteById(id);
        if (!docente.isPresent()) {
            return new ResponseEntity("Docente não encontrado", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(docente.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Docente converter(DocenteDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        Docente docente = modelMapper.map(dto, Docente.class);
        docente.setTipo(com.example.soaapi.model.enums.Role.DOCENTE);
        return docente;
    }
}