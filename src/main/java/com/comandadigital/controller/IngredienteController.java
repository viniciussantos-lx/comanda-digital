package com.comandadigital.controller;

import com.comandadigital.dto.ingrediente.IngredienteRequest;
import com.comandadigital.dto.ingrediente.IngredienteResponse;
import com.comandadigital.service.EstoqueService;
import com.comandadigital.service.IngredienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/admin/ingredientes")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class IngredienteController {

    private final IngredienteService ingredienteService;
    private final EstoqueService     estoqueService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IngredienteResponse criar(@RequestBody @Valid IngredienteRequest request) {
        return ingredienteService.criar(request);
    }

    /**
     * GET /api/admin/ingredientes
     * Lista ingredientes ativos com paginação (RNF-08).
     */
    @GetMapping
    public Page<IngredienteResponse> listar(
            @PageableDefault(size = 20, sort = "nome",
                direction = Sort.Direction.ASC) Pageable pageable) {
        return ingredienteService.listarAtivos(pageable);
    }

    @GetMapping("/{id}")
    public IngredienteResponse buscarPorId(@PathVariable Long id) {
        return ingredienteService.buscarPorId(id);
    }

    /**
     * GET /api/admin/ingredientes/{id}/saldo
     * Saldo atual de estoque do ingrediente (RF-031).
     */
    @GetMapping("/{id}/saldo")
    public BigDecimal saldo(@PathVariable Long id) {
        return estoqueService.buscarSaldo(id);
    }

    @PutMapping("/{id}")
    public IngredienteResponse atualizar(
            @PathVariable Long id,
            @RequestBody @Valid IngredienteRequest request) {
        return ingredienteService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Long id) {
        ingredienteService.inativar(id);
    }
}
