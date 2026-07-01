package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Estudante;
import com.example.soaapi.model.entity.Universidade;
import com.example.soaapi.model.repository.EstudanteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EstudanteService {

    private final EstudanteRepository repository;
    private final UniversidadeService universidadeService; // Injetado para buscar a universidade

    public EstudanteService(EstudanteRepository repository, UniversidadeService universidadeService) {
        this.repository = repository;
        this.universidadeService = universidadeService;
    }

    public List<Estudante> getEstudantes() {
        return repository.findAll();
    }

    public Optional<Estudante> getEstudanteById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Estudante salvar(Estudante estudante) {
        vincularUniversidade(estudante); // Faz o vínculo automático antes de validar
        validar(estudante);
        return repository.save(estudante);
    }

    @Transactional
    public void excluir(Estudante estudante) {
        Objects.requireNonNull(estudante.getId());
        repository.delete(estudante);
    }

    // Lógica do vínculo automático
    private void vincularUniversidade(Estudante estudante) {
        if (estudante.getEmail() != null && estudante.getEmail().contains("@")) {
            // Extrai a parte do email a partir do "@" (ex: "@ufjf.edu.br")
            String dominio = estudante.getEmail().substring(estudante.getEmail().indexOf("@"));

            // Busca a universidade no banco pelo domínio
            Universidade universidade = universidadeService.getUniversidadeByDominio(dominio)
                    .orElseThrow(() -> new RegraNegocioException("Nenhuma universidade cadastrada atende ao domínio: " + dominio));

            estudante.setUniversidade(universidade);
        }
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
        // Validação ajustada: Verifica apenas se o objeto foi preenchido pelo método vincularUniversidade
        if (estudante.getUniversidade() == null) {
            throw new RegraNegocioException("Universidade inválida ou não vinculada");
        }
    }
}