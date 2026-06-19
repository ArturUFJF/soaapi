package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Candidatura;
import com.example.soaapi.model.entity.Vaga;
import com.example.soaapi.model.enums.StatusCandidatura;
import com.example.soaapi.model.enums.StatusVaga;
import com.example.soaapi.model.repository.CandidaturaRepository;
import com.example.soaapi.model.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CandidaturaService {

    private CandidaturaRepository repository;
    private VagaRepository vagaRepository;

    public CandidaturaService(CandidaturaRepository repository, VagaRepository vagaRepository) {
        this.repository = repository;
        this.vagaRepository = vagaRepository;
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

    // RF15: aplicação em vaga. Bloqueia se a vaga não ta aberta ou se o estudante já se candidatou nela.
    @Transactional
    public Candidatura salvar(Candidatura candidatura) {
        validar(candidatura);

        Long vagaId = candidatura.getVaga().getId();
        Long estudanteId = candidatura.getEstudante().getId();

        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new RegraNegocioException("Vaga não encontrada"));
        if (vaga.getStatusVaga() != StatusVaga.ABERTA) {
            throw new RegraNegocioException("Vaga não está aberta para candidaturas");
        }
        if (repository.existsByEstudanteIdAndVagaId(estudanteId, vagaId)) {
            throw new RegraNegocioException("Estudante já se candidatou a esta vaga");
        }

        return repository.save(candidatura);
    }

    @Transactional
    public void excluir(Candidatura candidatura) {
        Objects.requireNonNull(candidatura.getId());
        repository.delete(candidatura);
    }

    // RF16: retirada de candidatura.
    @Transactional
    public void retirar(Candidatura candidatura) {
        Objects.requireNonNull(candidatura.getId());
        if (candidatura.getVaga().getStatusVaga() != StatusVaga.ABERTA) {
            throw new RegraNegocioException("Só é possível retirar candidatura de vaga aberta");
        }
        repository.delete(candidatura);
    }

    // RF18: o autor da vaga altera o status da candidatura. Dar uma olhada depois
    @Transactional
    public Candidatura atualizarStatus(Candidatura candidatura, StatusCandidatura novoStatus) {
        Objects.requireNonNull(candidatura.getId());
        if (novoStatus == null) {
            throw new RegraNegocioException("Status da candidatura inválido");
        }
        candidatura.setStatusCandidatura(novoStatus);
        return repository.save(candidatura);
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
