package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Candidatura;
import com.example.soaapi.model.repository.CandidaturaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CandidaturaService {

    private CandidaturaRepository repository;

    public CandidaturaService(CandidaturaRepository repository) {
        this.repository = repository;
    }

    public List<Candidatura> getCandidaturas() {
        return repository.findAll();
    }

    public Optional<Candidatura> getCandidaturaById(Long id) {
        return repository.findById(id);
    }

    public List<Candidatura> getCandidaturasByVaga(Long vagaId) {
        return repository.findByVagaId(vagaId);
    }

    public List<Candidatura> getCandidaturasByEstudante(Long estudanteId) {
        return repository.findByEstudanteId(estudanteId);
    }

    @Transactional
    public Candidatura salvar(Candidatura candidatura) {
        validar(candidatura);
        return repository.save(candidatura);
    }

    @Transactional
    public void excluir(Candidatura candidatura) {
        Objects.requireNonNull(candidatura.getId());
        repository.delete(candidatura);
    }

    public void validar(Candidatura candidatura) {
        if (candidatura.getEstudante() == null || candidatura.getEstudante().getId() == null || candidatura.getEstudante().getId() == 0) {
            throw new RegraNegocioException("Estudante inválido");
        }
        if (candidatura.getVaga() == null || candidatura.getVaga().getId() == null || candidatura.getVaga().getId() == 0) {
            throw new RegraNegocioException("Vaga inválida");
        }
        if (candidatura.getCurriculo() == null || candidatura.getCurriculo().trim().equals("")) {
            throw new RegraNegocioException("Currículo inválido");
        }
    }
}
