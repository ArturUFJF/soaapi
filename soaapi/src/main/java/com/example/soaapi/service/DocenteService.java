package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Docente;
import com.example.soaapi.model.repository.DocenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class DocenteService {

    private DocenteRepository repository;

    public DocenteService(DocenteRepository repository) {
        this.repository = repository;
    }

    public List<Docente> getDocentes() {
        return repository.findAll();
    }

    public Optional<Docente> getDocenteById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Docente salvar(Docente docente) {
        validar(docente);
        return repository.save(docente);
    }

    @Transactional
    public void excluir(Docente docente) {
        Objects.requireNonNull(docente.getId());
        repository.delete(docente);
    }

    public void validar(Docente docente) {
        if (docente.getNome() == null || docente.getNome().trim().equals("")) {
            throw new RegraNegocioException("Nome inválido");
        }
        if (docente.getEmail() == null || docente.getEmail().trim().equals("")) {
            throw new RegraNegocioException("Email inválido");
        }
        if (docente.getCpf() == null || docente.getCpf().trim().equals("")) {
            throw new RegraNegocioException("CPF inválido");
        }
        if (docente.getUniversidade() == null || docente.getUniversidade().getId() == null || docente.getUniversidade().getId() == 0) {
            throw new RegraNegocioException("Universidade inválida");
        }
    }
}
