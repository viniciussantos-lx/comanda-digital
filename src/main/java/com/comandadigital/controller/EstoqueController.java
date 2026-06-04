package com.comandadigital.controller;

import com.comandadigital.dto.estoque.EstoqueEntradaRequest;
import com.comandadigital.dto.estoque.EstoqueMovimentacaoResponse;
import com.comandadigital.dto.estoque.EstoqueSaidaManualRequest;
import com.comandadigital.dto.ingrediente.IngredienteResponse;
import com.comandadigital.entity.Usuario;
import com.comandadigital.service.EstoqueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/estoque")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class EstoqueController {

    private final EstoqueService estoqueService;

    /**
     * GET /api/admin/estoque/saldo
     * Saldo atual de todos os ingredientes ativos (RF-031).
     * Exibe saldoAtual e flag alertaEstoqueBaixo em cada item.
     */
    @GetMapping("/saldo")
    public List<IngredienteResponse> saldoGeral() {
        return estoqueService.listarSaldoGeral();
    }

    /**
     * GET /api/admin/estoque/alertas
     * Ingredientes abaixo do estoque mínimo (RF-032, RF-036).
     * Usado para o badge vermelho no menu e card no dashboard.
     */
    @GetMapping("/alertas")
    public List<IngredienteResponse> alertas() {
        return estoqueService.listarAlertas();
    }

    /**
     * POST /api/admin/estoque/entrada
     * Registra entrada manual de mercadoria (RF-028).
     * Atualiza custo unitário do ingrediente (RN-05).
     */
    @PostMapping("/entrada")
    @ResponseStatus(HttpStatus.CREATED)
    public EstoqueMovimentacaoResponse registrarEntrada(
            @RequestBody @Valid EstoqueEntradaRequest request,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        return estoqueService.registrarEntrada(request, usuarioLogado);
    }

    /**
     * POST /api/admin/estoque/movimentacao
     * Registra saída manual (RF-030).
     * Motivos: DESPERDICIO, VENCIMENTO, QUEBRA, USO_INTERNO, AJUSTE.
     */
    @PostMapping("/movimentacao")
    @ResponseStatus(HttpStatus.CREATED)
    public EstoqueMovimentacaoResponse registrarSaidaManual(
            @RequestBody @Valid EstoqueSaidaManualRequest request,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        return estoqueService.registrarSaidaManual(request, usuarioLogado);
    }

    /**
     * GET /api/admin/estoque/ingrediente/{id}/historico
     * Histórico paginado de movimentações de um ingrediente (RF-033).
     * ?page=0&size=20&sort=criadoEm,desc
     */
    @GetMapping("/ingrediente/{id}/historico")
    public Page<EstoqueMovimentacaoResponse> historico(
            @PathVariable Long id,
            @PageableDefault(size = 20, sort = "criadoEm",
                direction = Sort.Direction.DESC) Pageable pageable) {
        return estoqueService.historicoPorIngrediente(id, pageable);
    }
}
