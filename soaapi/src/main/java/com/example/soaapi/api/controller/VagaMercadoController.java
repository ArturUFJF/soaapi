package com.example.soaapi.api.controller;

import com.example.soaapi.api.dto.VagaMercadoDTO;
import com.example.soaapi.exception.RegraNegocioException;
import com.example.soaapi.model.entity.Categoria;
import com.example.soaapi.model.entity.Contratante;
import com.example.soaapi.model.entity.Universidade;
import com.example.soaapi.model.entity.Vaga;
import com.example.soaapi.model.entity.VagaMercado;
import com.example.soaapi.service.CategoriaService;
import com.example.soaapi.service.ContratanteService;
import com.example.soaapi.service.UniversidadeService;
import com.example.soaapi.service.VagaService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/vagas-mercado")
@RequiredArgsConstructor
@CrossOrigin
public class VagaMercadoController {

    // Substituímos o VagaMercadoService pelo VagaService genérico
    private final VagaService service;
    private final ContratanteService contratanteService;
    private final CategoriaService categoriaService;
    private final UniversidadeService universidadeService;

    @GetMapping()
    public ResponseEntity<Object> get() {
        // Busca todas as vagas e filtra apenas as que são VagaMercado
        List<Vaga> vagasMercado = service.getVagas().stream()
                .filter(vaga -> vaga instanceof VagaMercado)
                .collect(Collectors.toList());

        return ResponseEntity.ok(vagasMercado.stream()
                .map(vaga -> VagaMercadoDTO.create((VagaMercado) vaga))
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> get(@PathVariable Long id) {
        Optional<Vaga> vaga = service.getVagaById(id);

        // Verifica se a vaga existe E se ela é do tipo VagaMercado
        if (vaga.isEmpty() || !(vaga.get() instanceof VagaMercado)) {
            return new ResponseEntity<>("Vaga de mercado não encontrada", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(VagaMercadoDTO.create((VagaMercado) vaga.get()));
    }

    @PostMapping()
    public ResponseEntity<Object> post(@RequestBody VagaMercadoDTO dto) {
        try {
            VagaMercado vaga = converter(dto);
            // O VagaService aceita a VagaMercado por herança e roda a validação base!
            Vaga salva = service.salvar(vaga);
            return new ResponseEntity<>(salva, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> atualizar(@PathVariable Long id, @RequestBody VagaMercadoDTO dto) {
        Optional<Vaga> vagaExistente = service.getVagaById(id);

        // Proteção para não permitir atualizar uma vaga acadêmica na rota de vaga de mercado
        if (vagaExistente.isEmpty() || !(vagaExistente.get() instanceof VagaMercado)) {
            return new ResponseEntity<>("Vaga de mercado não encontrada", HttpStatus.NOT_FOUND);
        }

        try {
            VagaMercado vaga = converter(dto);
            vaga.setId(id);
            Vaga salva = service.salvar(vaga);
            return ResponseEntity.ok(salva);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> excluir(@PathVariable Long id) {
        Optional<Vaga> vaga = service.getVagaById(id);

        if (vaga.isEmpty() || !(vaga.get() instanceof VagaMercado)) {
            return new ResponseEntity<>("Vaga de mercado não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            // RF11: Usa a sua lógica de inativar se tiver candidaturas
            service.excluir(vaga.get());
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public VagaMercado converter(VagaMercadoDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        VagaMercado vaga = modelMapper.map(dto, VagaMercado.class);

        if (dto.getIdContratante() != null) {
            Optional<Contratante> contratante = contratanteService.getContratanteById(dto.getIdContratante());
            contratante.ifPresent(vaga::setContratante);
        }

        if (dto.getIdCategoria() != null) {
            Optional<Categoria> categoria = categoriaService.getCategoriaById(dto.getIdCategoria());
            categoria.ifPresent(vaga::setCategoria);
        }

        if (dto.getIdUniversidadesAlvo() != null && !dto.getIdUniversidadesAlvo().isEmpty()) {
            List<Universidade> universidades = new ArrayList<>();
            for (Long uniId : dto.getIdUniversidadesAlvo()) {
                universidadeService.getUniversidadeById(uniId).ifPresent(universidades::add);
            }
            vaga.setUniversidadesAlvo(universidades);
        }

        return vaga;
    }
}