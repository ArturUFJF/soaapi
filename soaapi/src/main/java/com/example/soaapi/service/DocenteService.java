package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Docente;
import com.example.soaapi.model.entity.Universidade;
import com.example.soaapi.model.repository.DocenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class DocenteService {

    private final DocenteRepository repository;
    private final UniversidadeService universidadeService;

    public DocenteService(DocenteRepository repository, UniversidadeService universidadeService) {
        this.repository = repository;
        this.universidadeService = universidadeService;
    }

    public List<Docente> getDocentes() {
        return repository.findAll();
    }

    public Optional<Docente> getDocenteById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Docente salvar(Docente docente) {
        vincularUniversidade(docente);
        validar(docente);
        return repository.save(docente);
    }

    @Transactional
    public void excluir(Docente docente) {
        Objects.requireNonNull(docente.getId());
        repository.delete(docente);
    }

    private void vincularUniversidade(Docente docente) {
        if (docente.getEmail() != null && docente.getEmail().contains("@")) {
            String dominio = docente.getEmail().substring(docente.getEmail().indexOf("@"));
            Universidade universidade = universidadeService.getUniversidadeByDominio(dominio)
                    .orElseThrow(() -> new RegraNegocioException("Nenhuma universidade cadastrada atende ao domínio: " + dominio));
            docente.setUniversidade(universidade);
        }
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
        if (docente.getUniversidade() == null) {
            throw new RegraNegocioException("Universidade inválida ou não vinculada");
        }
    }
}