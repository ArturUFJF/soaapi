package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.TokenDTO;
import com.example.soaapi.api.dto.UsuarioDTO;
import com.example.soaapi.api.dto.CredenciaisDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.exception.SenhaInvalidaException;
import com.example.soaapi.model.entity.Usuario;
import com.example.soaapi.security.JwtService;
import com.example.soaapi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@CrossOrigin
public class UsuarioController {

    private final UsuarioService service;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @GetMapping()
    public ResponseEntity get() {
        List<Usuario> usuarios = service.getUsuarios();
        return ResponseEntity.ok(usuarios.stream().map(UsuarioDTO::create).collect(Collectors.toList()));
    }

    @PostMapping("/auth")
    public TokenDTO autenticar(@RequestBody CredenciaisDTO credenciais) {
        try {
            // 1. Correção do Builder: instanciando o objeto de forma tradicional
            Usuario usuario = new Usuario();
            usuario.setEmail(credenciais.getEmail());
            usuario.setSenha(credenciais.getSenha());

            // 2. Correção do Void: chamamos o método direto, sem variável
            service.autenticar(usuario);

            // Se o código chegou nesta linha sem dar erro, a senha está correta!
            String token = jwtService.gerarToken(usuario);
            return new TokenDTO(usuario.getEmail(), token);

        } catch (UsernameNotFoundException | SenhaInvalidaException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }

    public Usuario converter(UsuarioDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(dto, Usuario.class);
    }
}