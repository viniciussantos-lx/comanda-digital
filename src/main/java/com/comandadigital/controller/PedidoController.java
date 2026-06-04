package com.comandadigital.controller;

import com.comandadigital.dto.pedido.PedidoCancelamentoRequest;
import com.comandadigital.dto.pedido.PedidoRequest;
import com.comandadigital.dto.pedido.PedidoResponse;
import com.comandadigital.entity.Usuario;
import com.comandadigital.enums.StatusPedido;
import com.comandadigital.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    // ── Área do cliente ─────────────────────────────────────────────────────

    /**
     * POST /api/pedidos
     * Cliente cria pedido. O usuarioId vem do JWT — nunca do body.
     */
    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENTE')")
    public PedidoResponse criar(
            @RequestBody @Valid PedidoRequest request,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        return pedidoService.criar(request, usuarioLogado.getId());
    }

    /**
     * GET /api/pedidos/meus
     * Cliente vê apenas seus próprios pedidos (RF-008).
     * Paginação: ?page=0&size=10&sort=criadoEm,desc
     */
    @GetMapping("/pedidos/meus")
    @PreAuthorize("hasRole('CLIENTE')")
    public Page<PedidoResponse> meusPedidos(
            @AuthenticationPrincipal Usuario usuarioLogado,
            @PageableDefault(size = 10, sort = "criadoEm",
                direction = Sort.Direction.DESC) Pageable pageable) {
        return pedidoService.listarDoCliente(usuarioLogado.getId(), pageable);
    }

    /**
     * GET /api/pedidos/{id}/status
     * Endpoint leve para o cliente acompanhar o status do pedido (RF-007).
     * Retorna apenas o status atual sem carregar todos os itens.
     */
    @GetMapping("/pedidos/{id}/status")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN','GERENTE','COZINHEIRO')")
    public StatusPedido acompanharStatus(@PathVariable Long id) {
        return pedidoService.buscarStatus(id);
    }

    // ── Área administrativa ─────────────────────────────────────────────────

    /**
     * GET /api/admin/pedidos
     * ADMIN/GERENTE/COZINHEIRO listam todos os pedidos (RF-019).
     * Filtros opcionais: ?status=RECEBIDO&inicio=2024-01-01T00:00&fim=2024-01-31T23:59
     * Paginação: ?page=0&size=20&sort=criadoEm,desc
     */
    @GetMapping("/admin/pedidos")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE','COZINHEIRO')")
    public Page<PedidoResponse> listarTodos(
            @RequestParam(required = false) StatusPedido status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @PageableDefault(size = 20, sort = "criadoEm",
                direction = Sort.Direction.DESC) Pageable pageable) {
        return pedidoService.listarComFiltros(status, inicio, fim, pageable);
    }

    /**
     * GET /api/admin/pedidos/{id}
     * Detalhe completo de um pedido para a cozinha (RF-020).
     */
    @GetMapping("/admin/pedidos/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE','COZINHEIRO')")
    public PedidoResponse detalhar(@PathVariable Long id) {
        return pedidoService.buscarPorId(id);
    }

    /**
     * PATCH /api/admin/pedidos/{id}/status
     * Avança o status no fluxo de produção.
     * Ex: ?novoStatus=CONFIRMADO
     */
    @PatchMapping("/admin/pedidos/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE','COZINHEIRO')")
    public PedidoResponse avancarStatus(
            @PathVariable Long id,
            @RequestParam StatusPedido novoStatus,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        return pedidoService.avancarStatus(id, novoStatus, usuarioLogado);
    }

    /**
     * PATCH /api/admin/pedidos/{id}/cancelar
     * Cancela pedido com motivo obrigatório (RF-018, RN-04).
     * Após EM_PREPARO: exige ADMIN ou GERENTE.
     * Faz estorno de estoque se necessário.
     */
    @PatchMapping("/admin/pedidos/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE','COZINHEIRO')")
    public PedidoResponse cancelar(
            @PathVariable Long id,
            @RequestBody @Valid PedidoCancelamentoRequest request,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        return pedidoService.cancelar(id, request, usuarioLogado);
    }
}
