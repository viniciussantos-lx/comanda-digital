package com.comandadigital.dto.pedido;

import com.comandadigital.entity.PedidoItem;

import java.math.BigDecimal;

public record PedidoItemResponse(
    Long       id,
    Long       pratoId,
    String     pratoNome,
    String     pratoFotoUrl,
    Integer    quantidade,
    BigDecimal precoUnitario,
    BigDecimal subtotal,
    String     observacoes
) {
    public static PedidoItemResponse from(PedidoItem item) {
        return new PedidoItemResponse(
            item.getId(),
            item.getPrato().getId(),
            item.getPrato().getNome(),
            item.getPrato().getFotoUrl(),
            item.getQuantidade(),
            item.getPrecoUnitario(),
            item.getSubtotal(),
            item.getObservacoes()
        );
    }
}
