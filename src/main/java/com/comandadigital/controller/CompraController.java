package com.comandadigital.controller;

import com.comandadigital.dto.compra.PedidoCompraRequest;
import com.comandadigital.dto.compra.PedidoCompraResponse;
import com.comandadigital.entity.Usuario;
import com.comandadigital.enums.StatusPedidoCompra;
import com.comandadigital.service.CompraService;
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

@RestController
@RequestMapping("/api/admin/compras")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class CompraController {

    private final CompraService compraService;

    /**
     * POST /api/admin/compras
     * Cria pedido de compra como RASCUNHO (RF-024).
     * Pode ser editado antes de enviar ao fornecedor.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoCompraResponse criar(
            @RequestBody @Valid PedidoCompraRequest request,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        return compraService.criar(request, usuarioLogado);
    }

    /**
     * GET /api/admin/compras
     * Lista pedidos de compra com paginação (RNF-08).
     * Filtro opcional: ?status=ENVIADO
     */
    @GetMapping
    public Page<PedidoCompraResponse> listar(
            @RequestParam(required = false) StatusPedidoCompra status,
            @PageableDefault(size = 20, sort = "criadoEm",
                direction = Sort.Direction.DESC) Pageable pageable) {
        return compraService.listar(status, pageable);
    }

    /**
     * GET /api/admin/compras/{id}
     * Detalhe completo com todos os itens.
     */
    @GetMapping("/{id}")
    public PedidoCompraResponse buscarPorId(@PathVariable Long id) {
        return compraService.buscarPorId(id);
    }

    /**
     * PUT /api/admin/compras/{id}
     * Atualiza pedido (apenas RASCUNHO pode ser editado).
     */
    @PutMapping("/{id}")
    public PedidoCompraResponse atualizar(
            @PathVariable Long id,
            @RequestBody @Valid PedidoCompraRequest request,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        return compraService.atualizar(id, request, usuarioLogado);
    }

    /**
     * PATCH /api/admin/compras/{id}/enviar
     * Muda status de RASCUNHO para ENVIADO.
     * Indica que o pedido foi comunicado ao fornecedor.
     */
    @PatchMapping("/{id}/enviar")
    public PedidoCompraResponse enviar(@PathVariable Long id) {
        return compraService.enviar(id);
    }

    /**
     * POST /api/admin/compras/{id}/receber
     * Registra recebimento da mercadoria (RF-025).
     * Dispara automaticamente:
     *   1. Entrada no estoque para cada item
     *   2. Atualização do custo unitário do ingrediente (RN-05)
     * Tudo em @Transactional no CompraService.
     */
    @PostMapping("/{id}/receber")
    public PedidoCompraResponse receberMercadoria(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuarioLogado) {
        return compraService.receberMercadoria(id, usuarioLogado);
    }

    /**
     * PATCH /api/admin/compras/{id}/cancelar
     * Cancela pedido (apenas RASCUNHO ou ENVIADO).
     * Pedidos RECEBIDOS não podem ser cancelados.
     */
    @PatchMapping("/{id}/cancelar")
    public PedidoCompraResponse cancelar(@PathVariable Long id) {
        return compraService.cancelar(id);
    }
}
