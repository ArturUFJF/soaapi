package com.example.soaapi.model.repository;

import com.example.soaapi.model.entity.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    // RF15: Verifica se o estudante já se candidatou àquela vaga específica antes de deixar ele aplicar
    boolean existsByEstudanteIdAndVagaId(Long estudanteId, Long vagaId);

    // RF11: Conta quantas candidaturas a vaga tem (se for > 0, o Service aplica exclusão lógica em vez de deletar físico)
    long countByVagaId(Long vagaId);

    // RF17: Traz todos os candidatos de uma vaga específica
    List<Candidatura> findByVagaId(Long vagaId);

    // Histórico do próprio estudante
    List<Candidatura> findByEstudanteId(Long estudanteId);
}