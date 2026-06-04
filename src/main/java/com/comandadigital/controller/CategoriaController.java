package com.comandadigital.controller;

import com.comandadigital.dto.categoria.CategoriaRequest;
import com.comandadigital.dto.categoria.CategoriaResponse;
import com.comandadigital.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public CategoriaResponse criar(@RequestBody @Valid CategoriaRequest request) {
        return categoriaService.criar(request);
    }

    /**
     * GET /api/categorias (público)
     * Lista categorias ativas ordenadas pelo campo 'ordem'.
     * Não paginado — quantidade pequena e fixa no cardápio.
     */
    @GetMapping("/publico")
    public List<CategoriaResponse> listarAtivas() {
        return categoriaService.listarAtivas();
    }

    /**
     * GET /api/admin/categorias
     * Lista todas as categorias com paginação (admin).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public Page<CategoriaResponse> listarTodas(
            @PageableDefault(size = 20, sort = "ordem",
                direction = Sort.Direction.ASC) Pageable pageable) {
        return categoriaService.listarTodas(pageable);
    }

    @GetMapping("/{id}")
    public CategoriaResponse buscarPorId(@PathVariable Long id) {
        return categoriaService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public CategoriaResponse atualizar(
            @PathVariable Long id,
            @RequestBody @Valid CategoriaRequest request) {
        return categoriaService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public void inativar(@PathVariable Long id) {
        categoriaService.inativar(id);
    }
}
