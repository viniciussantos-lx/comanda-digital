package com.comandadigital.controller;

import com.comandadigital.dto.fornecedorProduto.FornecedorProdutoResponse;
import com.comandadigital.service.FornecedorProdutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/cotacao")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class CotacaoController {

    private final FornecedorProdutoService fornecedorProdutoService;

    /**
     * GET /api/admin/cotacao/{ingredienteId}
     * Cotação comparativa: todos os fornecedores que vendem o ingrediente,
     * ordenados por preço crescente (RF-023).
     *
     * Resposta inclui: fornecedor, preço, unidade de venda, prazo de entrega
     * e flag de preferencial. O front-end exibe lado a lado para comparação.
     */
    @GetMapping("/{ingredienteId}")
    public List<FornecedorProdutoResponse> cotacao(
            @PathVariable Long ingredienteId) {
        return fornecedorProdutoService.cotacao(ingredienteId);
    }
}
