package com.example.soaapi.model.repository;

import com.example.soaapi.model.entity.Contratante;
import com.example.soaapi.model.enums.StatusContratante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContratanteRepository extends JpaRepository<Contratante, Long> {

    // RF05: Permite ao Admin ver apenas quem está esperando aprovação
    List<Contratante> findByStatusContratante(StatusContratante status);
    boolean existsByCnpj(String cnpj);
}