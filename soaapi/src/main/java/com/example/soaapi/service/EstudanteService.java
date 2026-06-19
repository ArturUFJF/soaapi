package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Estudante;
import com.example.soaapi.model.repository.EstudanteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EstudanteService {

    private EstudanteRepository repository;

    public EstudanteService(EstudanteRepository repository) {
        this.repository = repository;
    }

    public List<Estudante> getEstudantes() {
        return repository.findAll();
    }

    public Optional<Estudante> getEstudanteById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Estudante salvar(Estudante estudante) {
        validar(estudante);
        return repository.save(estudante);
    }

    @Transactional
    public void excluir(Estudante estudante) {
        Objects.requireNonNull(estudante.getId());
        repository.delete(estudante);
    }

    public void validar(Estudante estudante) {
        if (estudante.getNome() == null || estudante.getNome().trim().equals("")) {
            throw new RegraNegocioException("Nome inválido");
        }
        if (estudante.getEmail() == null || estudante.getEmail().trim().equals("")) {
            throw new RegraNegocioException("Email inválido");
        }
        if (estudante.getCpf() == null || estudante.getCpf().trim().equals("")) {
            throw new RegraNegocioException("CPF inválido");
        }
        if (estudante.getMatricula() == null || estudante.getMatricula().trim().equals("")) {
            throw new RegraNegocioException("Matrícula inválida");
        }
        if (estudante.getCurso() == null || estudante.getCurso().trim().equals("")) {
            throw new RegraNegocioException("Curso inválido");
        }
        if (estudante.getUniversidade() == null || estudante.getUniversidade().getId() == null || estudante.getUniversidade().getId() == 0) {
            throw new RegraNegocioException("Universidade inválida");
        }
    }
}
