package com.example.soaapi.config;

import com.example.soaapi.model.entity.Admin;
import com.example.soaapi.model.enums.Role;
import com.example.soaapi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        boolean adminExiste = usuarioService.getUsuarios().stream()
                .anyMatch(u -> u.getEmail().equals("admin@teste.com"));

        if (!adminExiste) {
            Admin admin = new Admin();
            admin.setNome("Chefe da API");
            admin.setEmail("admin@teste.com");
            admin.setCpf("00000000000");
            admin.setTipo(Role.ADMIN_GERAL);

            // Aqui o SEU próprio sistema gera o hash perfeito para a senha "123"
            admin.setSenha(passwordEncoder.encode("123"));

            usuarioService.salvar(admin);
            System.out.println("ADMIN GERADO AUTOMATICAMENTE COM A SENHA: 123");
        }
    }
}