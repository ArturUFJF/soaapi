package com.example.soaapi.model.repository;

import com.example.soaapi.model.entity.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    boolean existsByEstudanteIdAndVagaId(Long estudanteId, Long vagaId);

    long countByVagaId(Long vagaId);

    List<Candidatura> findByVagaId(Long vagaId);

    List<Candidatura> findByEstudanteId(Long estudanteId);
}