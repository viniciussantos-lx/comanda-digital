package com.comandadigital.dto.pedido;

import com.comandadigital.entity.Pedido;
import com.comandadigital.enums.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
    Long                     id,
    Long                     usuarioId,
    String                   usuarioNome,
    String                   usuarioTelefone,
    StatusPedido             status,
    BigDecimal               valorTotal,
    String                   enderecoEntrega,
    String                   observacoes,
    String                   motivoCancelamento,
    LocalDateTime            criadoEm,
    LocalDateTime            atualizadoEm,
    List<PedidoItemResponse> itens
) {
    public static PedidoResponse from(Pedido p) {
        List<PedidoItemResponse> itensDto = p.getItens().stream()
            .map(PedidoItemResponse::from)
            .toList();

        return new PedidoResponse(
            p.getId(),
            p.getUsuario().getId(),
            p.getUsuario().getNome(),
            p.getUsuario().getTelefone(),
            p.getStatus(),
            p.getValorTotal(),
            p.getEnderecoEntrega(),
            p.getObservacoes(),
            p.getMotivoCancelamento(),
            p.getCriadoEm(),
            p.getAtualizadoEm(),
            itensDto
        );
    }
}
