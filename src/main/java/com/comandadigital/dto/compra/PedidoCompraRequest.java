package com.comandadigital.dto.compra;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// ── Request: criar pedido de compra ───────────────────────────────────────────
public record PedidoCompraRequest(

    @NotNull(message = "Fornecedor é obrigatório")
    Long fornecedorId,

    @Size(max = 500)
    String observacoes,

    LocalDateTime dataPrevistaEntrega,

    @NotEmpty(message = "O pedido deve ter pelo menos um item")
    @Valid
    List<PedidoCompraItemRequest> itens
) {}
