package com.example.soaapi.model.repository;

import com.example.soaapi.model.entity.Universidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UniversidadeRepository extends JpaRepository<Universidade, Long> {

    Optional<Universidade> findByDominio(String dominio);
}