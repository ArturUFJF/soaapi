package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.ContratanteDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Contratante;
import com.example.soaapi.service.ContratanteService;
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
@RequestMapping("/api/v1/contratantes")
@RequiredArgsConstructor
@CrossOrigin
public class ContratanteController {

    private final ContratanteService service;
    private final PasswordEncoder passwordEncoder; // Injetado para criptografar a senha!

    @GetMapping()
    public ResponseEntity get() {
        List<Contratante> contratantes = service.getContratantes();
        return ResponseEntity.ok(contratantes.stream().map(ContratanteDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Contratante> contratante = service.getContratanteById(id);
        if (!contratante.isPresent()) {
            return new ResponseEntity("Contratante não encontrado", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(contratante.map(ContratanteDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody ContratanteDTO dto) {
        try {
            // Validação de senha
            if (dto.getSenha() == null || dto.getSenha().trim().equals("") ||
                    dto.getSenhaRepeticao() == null || dto.getSenhaRepeticao().trim().equals("")) {
                return ResponseEntity.badRequest().body("Senha inválida");
            }
            if (!dto.getSenha().equals(dto.getSenhaRepeticao())) {
                return ResponseEntity.badRequest().body("As senhas não conferem");
            }

            Contratante contratante = converter(dto);
            // Salva a senha já criptografada pelo BCrypt
            contratante.setSenha(passwordEncoder.encode(dto.getSenha()));

            contratante = service.salvar(contratante);
            return new ResponseEntity(contratante, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody ContratanteDTO dto) {
        if (!service.getContratanteById(id).isPresent()) {
            return new ResponseEntity("Contratante não encontrado", HttpStatus.NOT_FOUND);
        }
        try {
            Contratante contratante = converter(dto);
            contratante.setId(id);

            // Se o usuário mandou uma nova senha, criptografa e atualiza
            if (dto.getSenha() != null && !dto.getSenha().trim().isEmpty()) {
                if (!dto.getSenha().equals(dto.getSenhaRepeticao())) {
                    return ResponseEntity.badRequest().body("As senhas não conferem");
                }
                contratante.setSenha(passwordEncoder.encode(dto.getSenha()));
            } else {
                // Se não mandou, recuperamos a senha antiga do banco para não sobrescrever com nulo
                Contratante antigo = service.getContratanteById(id).get();
                contratante.setSenha(antigo.getSenha());
            }

            service.salvar(contratante);
            return ResponseEntity.ok(contratante);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Contratante> contratante = service.getContratanteById(id);
        if (!contratante.isPresent()) {
            return new ResponseEntity("Contratante não encontrado", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(contratante.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Contratante converter(ContratanteDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        Contratante contratante = modelMapper.map(dto, Contratante.class);
        contratante.setTipo(com.example.soaapi.model.enums.Role.CONTRATANTE);
        return contratante;
    }
}