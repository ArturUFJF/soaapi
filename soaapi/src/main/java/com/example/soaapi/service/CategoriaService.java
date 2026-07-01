package com.example.soaapi.service;

import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Categoria;
import com.example.soaapi.model.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CategoriaService {

    private CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    public List<Categoria> getCategorias() {
        return repository.findAll();
    }

    public Optional<Categoria> getCategoriaById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Categoria salvar(Categoria categoria) {
        validar(categoria);
        return repository.save(categoria);
    }

    @Transactional
    public void excluir(Categoria categoria) {
        Objects.requireNonNull(categoria.getId());
        repository.delete(categoria);
    }

    public void validar(Categoria categoria) {
        if (categoria.getDescricao() == null || categoria.getDescricao().trim().equals("")) {
            throw new RegraNegocioException("Descrição inválida");
        }
        if (categoria.getCargaHorariaMinima() == null || categoria.getCargaHorariaMinima() == 0) {
            throw new RegraNegocioException("Carga Horária Mínima inválida");
        }
        if (categoria.getCargaHorariaMaxima() == null || categoria.getCargaHorariaMaxima() == 0) {
            throw new RegraNegocioException("Carga Horária Máxima inválida");
        }
        if (categoria.getSigla() == null || categoria.getSigla().trim().equals("")) {
            throw new RegraNegocioException("Sigla inválida");
        }
        if (categoria.getNome() == null || categoria.getNome().trim().equals("")) {
            throw new RegraNegocioException("Nome inválido");
        }
    }
}
