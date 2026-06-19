package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Competencia;
import com.example.soaapi.model.repository.CompetenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CompetenciaService {

    private CompetenciaRepository repository;

    public CompetenciaService(CompetenciaRepository repository) {
        this.repository = repository;
    }

    public List<Competencia> getCompetencias() {
        return repository.findAll();
    }

    public Optional<Competencia> getCompetenciaById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Competencia salvar(Competencia competencia) {
        validar(competencia);
        return repository.save(competencia);
    }

    @Transactional
    public void excluir(Competencia competencia) {
        Objects.requireNonNull(competencia.getId());
        repository.delete(competencia);
    }

    public void validar(Competencia competencia) {
        if (competencia.getNome() == null || competencia.getNome().trim().equals("")) {
            throw new RegraNegocioException("Nome inválido");
        }
    }
}
