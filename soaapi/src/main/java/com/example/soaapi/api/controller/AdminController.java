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

    // Substituímos o AdminService pelo UsuarioService
    private final UsuarioService service;
    private final PasswordEncoder passwordEncoder; // Injetado para criptografar a senha!

    @GetMapping()
    public ResponseEntity get() {
        // Busca todos os usuários, mas filtra apenas os que são instâncias de Admin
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
            // Salva a senha já criptografada pelo BCrypt
            admin.setSenha(passwordEncoder.encode(dto.getSenha()));

            // O UsuarioService aceita o Admin normalmente por herança
            Usuario salvo = service.salvar(admin);
            return new ResponseEntity(salvo, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody AdminDTO dto) {
        Optional<Usuario> existente = service.getUsuarioById(id);

        // Valida novamente para não permitir que o ID de um aluno seja atualizado via rota de admin
        if (!existente.isPresent() || !(existente.get() instanceof Admin)) {
            return new ResponseEntity("Admin não encontrado", HttpStatus.NOT_FOUND);
        }

        try {
            Admin admin = converter(dto);
            admin.setId(id);

            // Se o usuário mandou uma nova senha, criptografa e atualiza
            if (dto.getSenha() != null && !dto.getSenha().trim().isEmpty()) {
                if (!dto.getSenha().equals(dto.getSenhaRepeticao())) {
                    return ResponseEntity.badRequest().body("As senhas não conferem");
                }
                admin.setSenha(passwordEncoder.encode(dto.getSenha()));
            } else {
                // Se não mandou, recuperamos a senha antiga do banco para não sobrescrever com nulo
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