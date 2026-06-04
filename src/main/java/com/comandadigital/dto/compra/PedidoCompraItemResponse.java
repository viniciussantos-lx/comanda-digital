package com.comandadigital.dto.compra;

import com.comandadigital.entity.PedidoCompraItem;
import java.math.BigDecimal;

public record PedidoCompraItemResponse(
    Long       id,
    Long       ingredienteId,
    String     ingredienteNome,
    String     unidadeMedida,
    BigDecimal quantidade,
    BigDecimal precoUnitario,
    BigDecimal subtotal,
    String     observacoes
) {
    public static PedidoCompraItemResponse from(PedidoCompraItem item) {
        return new PedidoCompraItemResponse(
            item.getId(),
            item.getIngrediente().getId(),
            item.getIngrediente().getNome(),
            item.getIngrediente().getUnidadeMedida(),
            item.getQuantidade(),
            item.getPrecoUnitario(),
            item.getSubtotal(),
            item.getObservacoes()
        );
    }
}
