package com.comandadigital.dto.compra;

import com.comandadigital.entity.PedidoCompra;
import com.comandadigital.enums.StatusPedidoCompra;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoCompraResponse(
    Long                          id,
    Long                          fornecedorId,
    String                        fornecedorNome,
    Long                          usuarioId,
    String                        usuarioNome,
    StatusPedidoCompra            status,
    BigDecimal                    valorTotal,
    String                        observacoes,
    LocalDateTime                 dataPrevistaEntrega,
    LocalDateTime                 dataRecebimento,
    LocalDateTime                 criadoEm,
    LocalDateTime                 atualizadoEm,
    List<PedidoCompraItemResponse> itens
) {
    public static PedidoCompraResponse from(PedidoCompra pc) {
        List<PedidoCompraItemResponse> itensDto = pc.getItens().stream()
            .map(PedidoCompraItemResponse::from)
            .toList();

        return new PedidoCompraResponse(
            pc.getId(),
            pc.getFornecedor().getId(),
            pc.getFornecedor().getRazaoSocial(),
            pc.getUsuario().getId(),
            pc.getUsuario().getNome(),
            pc.getStatus(),
            pc.getValorTotal(),
            pc.getObservacoes(),
            pc.getDataPrevistaEntrega(),
            pc.getDataRecebimento(),
            pc.getCriadoEm(),
            pc.getAtualizadoEm(),
            itensDto
        );
    }
}
