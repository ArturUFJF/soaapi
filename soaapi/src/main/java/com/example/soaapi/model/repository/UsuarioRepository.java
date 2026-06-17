package com.example.soaapi.model.repository;

import com.example.soaapi.model.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Essencial para o RF06 (Login) e para checar duplicidade no cadastro
    Optional<Usuario> findByEmail(String email);

    boolean existsByCpf(String cpf);
}