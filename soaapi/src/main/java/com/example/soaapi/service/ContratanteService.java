package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Contratante;
import com.example.soaapi.model.enums.StatusContratante;
import com.example.soaapi.model.repository.ContratanteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ContratanteService {

    private ContratanteRepository repository;

    public ContratanteService(ContratanteRepository repository) {
        this.repository = repository;
    }

    public List<Contratante> getContratantes() {
        return repository.findAll();
    }

    public Optional<Contratante> getContratanteById(Long id) {
        return repository.findById(id);
    }

    // RF05: Admin lista os contratantes por status
    public List<Contratante> getContratantesByStatus(StatusContratante status) {
        return repository.findByStatusContratante(status);
    }

    // RF04: cadastro de contratante
    @Transactional
    public Contratante salvar(Contratante contratante) {
        validar(contratante);
        if (contratante.getId() == null) {
            contratante.setStatusContratante(StatusContratante.PENDENTE);
        }
        return repository.save(contratante);
    }

    // RF05: Admin muda o status de uma conta para APROVADO ou REJEITADO
    @Transactional
    public Contratante moderar(Contratante contratante, StatusContratante novoStatus) {
        if (novoStatus != StatusContratante.APROVADO && novoStatus != StatusContratante.REJEITADO) {
            throw new RegraNegocioException("Status de moderação inválido");
        }
        contratante.setStatusContratante(novoStatus);
        return repository.save(contratante);
    }

    @Transactional
    public void excluir(Contratante contratante) {
        Objects.requireNonNull(contratante.getId());
        repository.delete(contratante);
    }

    public void validar(Contratante contratante) {
        if (contratante.getNome() == null || contratante.getNome().trim().equals("")) {
            throw new RegraNegocioException("Nome inválido");
        }
        if (contratante.getEmail() == null || contratante.getEmail().trim().equals("")) {
            throw new RegraNegocioException("Email inválido");
        }
        if (contratante.getCpf() == null || contratante.getCpf().trim().equals("")) {
            throw new RegraNegocioException("CPF inválido");
        }
        if (contratante.getNomeEmpresa() == null || contratante.getNomeEmpresa().trim().equals("")) {
            throw new RegraNegocioException("Nome Empresa inválido");
        }
        if (contratante.getCnpj() == null || contratante.getCnpj().trim().equals("")) {
            throw new RegraNegocioException("CNPJ inválido");
        }
    }
}
