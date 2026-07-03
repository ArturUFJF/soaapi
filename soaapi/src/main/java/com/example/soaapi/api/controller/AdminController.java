package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.AdminDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Admin;
import com.example.soaapi.model.entity.Usuario;
import com.example.soaapi.service.UsuarioService;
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
@RequestMapping("/api/v1/admins")
@RequiredArgsConstructor
@CrossOrigin
public class AdminController {

    private final UsuarioService service;
    private final PasswordEncoder passwordEncoder; // Injetado para criptografar a senha!

    @GetMapping()
    public ResponseEntity get() {
        List<Usuario> admins = service.getUsuarios().stream()
                .filter(usuario -> usuario instanceof Admin)
                .collect(Collectors.toList());

        return ResponseEntity.ok(admins.stream()
                .map(admin -> AdminDTO.create((Admin) admin))
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Usuario> usuario = service.getUsuarioById(id);

        // Verifica se o usuário existe E se ele é um Admin
        if (!usuario.isPresent() || !(usuario.get() instanceof Admin)) {
            return new ResponseEntity("Admin não encontrado", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(AdminDTO.create((Admin) usuario.get()));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody AdminDTO dto) {
        try {
            // Validação de senha
            if (dto.getSenha() == null || dto.getSenha().trim().equals("") ||
                    dto.getSenhaRepeticao() == null || dto.getSenhaRepeticao().trim().equals("")) {
                return ResponseEntity.badRequest().body("Senha inválida");
            }
            if (!dto.getSenha().equals(dto.getSenhaRepeticao())) {
                return ResponseEntity.badRequest().body("As senhas não conferem");
            }

            Admin admin = converter(dto);
            admin.setSenha(passwordEncoder.encode(dto.getSenha()));

            Usuario salvo = service.salvar(admin);
            return new ResponseEntity(salvo, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody AdminDTO dto) {
        Optional<Usuario> existente = service.getUsuarioById(id);

        if (!existente.isPresent() || !(existente.get() instanceof Admin)) {
            return new ResponseEntity("Admin não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            Admin admin = converter(dto);
            admin.setId(id);

            if (dto.getSenha() != null && !dto.getSenha().trim().isEmpty()) {
                if (!dto.getSenha().equals(dto.getSenhaRepeticao())) {
                    return ResponseEntity.badRequest().body("As senhas não conferem");
                }
                admin.setSenha(passwordEncoder.encode(dto.getSenha()));
            } else {
                admin.setSenha(existente.get().getSenha());
            }

            Usuario salvo = service.salvar(admin);
            return ResponseEntity.ok(salvo);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Usuario> usuario = service.getUsuarioById(id);

        if (!usuario.isPresent() || !(usuario.get() instanceof Admin)) {
            return new ResponseEntity("Admin não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            service.excluir(usuario.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Admin converter(AdminDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        Admin admin = modelMapper.map(dto, Admin.class);
        admin.setTipo(com.example.soaapi.model.enums.Role.ADMIN_GERAL);
        return admin;
    }
}