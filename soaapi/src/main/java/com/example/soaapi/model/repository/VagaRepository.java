package com.example.soaapi.model.repository;

import com.example.soaapi.model.entity.Vaga;
import com.example.soaapi.model.enums.StatusVaga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VagaRepository extends JpaRepository<Vaga, Long> {

    // RF12: Busca todas as vagas abertas que já passaram da data limite (usado pelo Cron Job)
    List<Vaga> findByStatusVagaAndDataLimiteBefore(StatusVaga status, LocalDateTime data);

    // RF13 & RF14: O Feed dinâmico do Estudante com filtros avançados
    @Query("SELECT v FROM Vaga v WHERE v.statusVaga = 'ABERTA' AND (" +
            "  (v.id IN (SELECT va.id FROM VagaAcademica va WHERE va.docente.universidade.id = :universidadeId)) OR " +
            "  (v.id IN (SELECT vm.id FROM VagaMercado vm JOIN vm.universidadesAlvo u WHERE u.id = :universidadeId))" +
            ") " +
            "AND (:titulo IS NULL OR LOWER(v.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')) OR LOWER(v.descricao) LIKE LOWER(CONCAT('%', :titulo, '%'))) " +
            "AND (:categoriaId IS NULL OR v.categoria.id = :categoriaId)")
    List<Vaga> buscarFeedEstudante(
            @Param("universidadeId") Long universidadeId,
            @Param("titulo") String titulo,
            @Param("categoriaId") Long categoriaId
    );
}