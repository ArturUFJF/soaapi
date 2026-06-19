package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Vaga;
import com.example.soaapi.model.enums.StatusVaga;
import com.example.soaapi.model.repository.CandidaturaRepository;
import com.example.soaapi.model.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class VagaService {

    private VagaRepository repository;
    private CandidaturaRepository candidaturaRepository;

    public VagaService(VagaRepository repository, CandidaturaRepository candidaturaRepository) {
        this.repository = repository;
        this.candidaturaRepository = candidaturaRepository;
    }

    public List<Vaga> getVagas() {
        return repository.findAll();
    }

    public Optional<Vaga> getVagaById(Long id) {
        return repository.findById(id);
    }

    // RF13 e RF14: feed do estudante (só vagas ABERTAS da universidade dele) com filtros opcionais
    public List<Vaga> buscarFeedEstudante(Long universidadeId, String titulo, Long categoriaId) {
        return repository.buscarFeedEstudante(universidadeId, titulo, categoriaId);
    }

    @Transactional
    public Vaga salvar(Vaga vaga) {
        validar(vaga);
        return repository.save(vaga);
    }

    // RF11: exclusão de vaga. Se a vaga já tem candidatura, não apaga: marca como INATIVA.
    @Transactional
    public void excluir(Vaga vaga) {
        Objects.requireNonNull(vaga.getId());
        if (candidaturaRepository.countByVagaId(vaga.getId()) > 0) {
            vaga.setStatusVaga(StatusVaga.INATIVA);
            repository.save(vaga);
        } else {
            repository.delete(vaga);
        }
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
