package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Universidade;
import com.example.soaapi.model.repository.UniversidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class UniversidadeService {

    private UniversidadeRepository repository;

    public UniversidadeService(UniversidadeRepository repository) {
        this.repository = repository;
    }

    public List<Universidade> getUniversidades() {
        return repository.findAll();
    }

    public Optional<Universidade> getUniversidadeById(Long id) {
        return repository.findById(id);
    }

    public Optional<Universidade> getUniversidadeByDominio(String dominio) {
        return repository.findByDominio(dominio);
    }

    @Transactional
    public Universidade salvar(Universidade universidade) {
        validar(universidade);
        return repository.save(universidade);
    }

    @Transactional
    public void excluir(Universidade universidade) {
        Objects.requireNonNull(universidade.getId());
        repository.delete(universidade);
    }

    public void validar(Universidade universidade) {
        if (universidade.getNome() == null || universidade.getNome().trim().equals("")) {
            throw new RegraNegocioException("Nome inválido");
        }
        if (universidade.getSigla() == null || universidade.getSigla().trim().equals("")) {
            throw new RegraNegocioException("Sigla inválida");
        }
        if (universidade.getDominio() == null || universidade.getDominio().trim().equals("")) {
            throw new RegraNegocioException("Domínio inválido");
        }
    }
}
