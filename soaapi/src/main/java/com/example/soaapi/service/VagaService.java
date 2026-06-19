package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Vaga;
import com.example.soaapi.model.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class VagaService {

    private VagaRepository repository;

    public VagaService(VagaRepository repository) {
        this.repository = repository;
    }

    public List<Vaga> getVagas() {
        return repository.findAll();
    }

    public Optional<Vaga> getVagaById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Vaga salvar(Vaga vaga) {
        validar(vaga);
        return repository.save(vaga);
    }

    @Transactional
    public void excluir(Vaga vaga) {
        Objects.requireNonNull(vaga.getId());
        repository.delete(vaga);
    }

    public void validar(Vaga vaga) {
        if (vaga.getTitulo() == null || vaga.getTitulo().trim().equals("")) {
            throw new RegraNegocioException("Título inválido");
        }
        if (vaga.getDescricao() == null || vaga.getDescricao().trim().equals("")) {
            throw new RegraNegocioException("Descrição inválida");
        }
        if (vaga.getRequisitos() == null || vaga.getRequisitos().trim().equals("")) {
            throw new RegraNegocioException("Requisitos inválidos");
        }
        if (vaga.getCategoria() == null || vaga.getCategoria().getId() == null || vaga.getCategoria().getId() == 0) {
            throw new RegraNegocioException("Categoria inválida");
        }
    }
}
