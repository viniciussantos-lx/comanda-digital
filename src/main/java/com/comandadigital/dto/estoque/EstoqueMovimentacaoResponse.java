package com.comandadigital.dto.estoque;

import com.comandadigital.entity.EstoqueMovimentacao;
import com.comandadigital.enums.MotivoMovimentacao;
import com.comandadigital.enums.TipoMovimentacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record EstoqueMovimentacaoResponse(
    Long               id,
    Long               ingredienteId,
    String             ingredienteNome,
    String             unidadeMedida,
    Long               fornecedorId,
    String             fornecedorNome,
    Long               pedidoId,
    Long               usuarioId,
    String             usuarioNome,
    TipoMovimentacao   tipo,
    MotivoMovimentacao motivo,
    BigDecimal         quantidade,
    String             lote,
    LocalDate          validade,
    BigDecimal         custoUnitario,
    String             observacao,
    LocalDateTime      criadoEm
) {
    public static EstoqueMovimentacaoResponse from(EstoqueMovimentacao m) {
        return new EstoqueMovimentacaoResponse(
            m.getId(),
            m.getIngrediente().getId(),
            m.getIngrediente().getNome(),
            m.getIngrediente().getUnidadeMedida(),
            m.getFornecedor() != null ? m.getFornecedor().getId()      : null,
            m.getFornecedor() != null ? m.getFornecedor().getRazaoSocial() : null,
            m.getPedido()     != null ? m.getPedido().getId()          : null,
            m.getUsuario()    != null ? m.getUsuario().getId()         : null,
            m.getUsuario()    != null ? m.getUsuario().getNome()       : null,
            m.getTipo(),
            m.getMotivo(),
            m.getQuantidade(),
            m.getLote(),
            m.getValidade(),
            m.getCustoUnitario(),
            m.getObservacao(),
            m.getCriadoEm()
        );
    }
}
