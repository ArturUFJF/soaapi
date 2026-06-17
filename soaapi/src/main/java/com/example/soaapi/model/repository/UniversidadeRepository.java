package com.example.soaapi.model.repository;

import com.example.soaapi.model.entity.Universidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UniversidadeRepository extends JpaRepository<Universidade, Long> {

    // Usado no RF03 para achar a universidade pelo final do e-mail do aluno/professor
    Optional<Universidade> findByDominio(String dominio);
}