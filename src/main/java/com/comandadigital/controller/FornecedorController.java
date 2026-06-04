package com.comandadigital.controller;

import com.comandadigital.dto.fornecedor.FornecedorRequest;
import com.comandadigital.dto.fornecedor.FornecedorResponse;
import com.comandadigital.dto.fornecedorProduto.FornecedorProdutoRequest;
import com.comandadigital.dto.fornecedorProduto.FornecedorProdutoResponse;
import com.comandadigital.service.FornecedorProdutoService;
import com.comandadigital.service.FornecedorService;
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
@RequestMapping("/api/admin/fornecedores")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class FornecedorController {

    private final FornecedorService        fornecedorService;
    private final FornecedorProdutoService fornecedorProdutoService;

    // ── CRUD de fornecedores ────────────────────────────────────────────────

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorResponse criar(@RequestBody @Valid FornecedorRequest request) {
        return fornecedorService.criar(request);
    }

    /**
     * GET /api/admin/fornecedores
     * Lista todos os fornecedores ativos com paginação (RNF-08).
     */
    @GetMapping
    public Page<FornecedorResponse> listar(
            @PageableDefault(size = 20, sort = "razaoSocial",
                direction = Sort.Direction.ASC) Pageable pageable) {
        return fornecedorService.listarAtivos(pageable);
    }

    @GetMapping("/{id}")
    public FornecedorResponse buscarPorId(@PathVariable Long id) {
        return fornecedorService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public FornecedorResponse atualizar(
            @PathVariable Long id,
            @RequestBody @Valid FornecedorRequest request) {
        return fornecedorService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Long id) {
        fornecedorService.inativar(id);
    }

    // ── Catálogo de produtos do fornecedor (RF-022) ─────────────────────────

    /**
     * POST /api/admin/fornecedores/{id}/produtos
     * Vincula um ingrediente ao fornecedor com preço e unidade de venda.
     */
    @PostMapping("/{id}/produtos")
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorProdutoResponse adicionarProduto(
            @PathVariable Long id,
            @RequestBody @Valid FornecedorProdutoRequest request) {
        return fornecedorProdutoService.adicionar(id, request);
    }

    /**
     * GET /api/admin/fornecedores/{id}/produtos
     * Lista todos os ingredientes disponíveis neste fornecedor.
     */
    @GetMapping("/{id}/produtos")
    public List<FornecedorProdutoResponse> listarProdutos(@PathVariable Long id) {
        return fornecedorProdutoService.listarPorFornecedor(id);
    }

    /**
     * PUT /api/admin/fornecedores/produtos/{produtoId}
     * Atualiza preço ou unidade de um produto no catálogo.
     */
    @PutMapping("/produtos/{produtoId}")
    public FornecedorProdutoResponse atualizarProduto(
            @PathVariable Long produtoId,
            @RequestBody @Valid FornecedorProdutoRequest request) {
        return fornecedorProdutoService.atualizar(produtoId, request);
    }

    /**
     * DELETE /api/admin/fornecedores/produtos/{produtoId}
     * Remove produto do catálogo do fornecedor.
     */
    @DeleteMapping("/produtos/{produtoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerProduto(@PathVariable Long produtoId) {
        fornecedorProdutoService.remover(produtoId);
    }
}
