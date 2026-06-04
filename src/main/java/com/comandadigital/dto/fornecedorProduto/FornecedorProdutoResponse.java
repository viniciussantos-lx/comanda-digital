package com.comandadigital.dto.fornecedorProduto;

import com.comandadigital.entity.FornecedorProduto;

import java.math.BigDecimal;

public record FornecedorProdutoResponse(
    Long       id,
    Long       fornecedorId,
    String     fornecedorNome,
    Long       ingredienteId,
    String     ingredienteNome,
    String     unidadeMedida,
    BigDecimal preco,
    String     unidadeVenda,
    Integer    prazoEntregaDias,
    Boolean    preferencial
) {
    public static FornecedorProdutoResponse from(FornecedorProduto fp) {
        return new FornecedorProdutoResponse(
            fp.getId(),
            fp.getFornecedor().getId(),
            fp.getFornecedor().getRazaoSocial(),
            fp.getIngrediente().getId(),
            fp.getIngrediente().getNome(),
            fp.getIngrediente().getUnidadeMedida(),
            fp.getPreco(),
            fp.getUnidadeVenda(),
            fp.getPrazoEntregaDias(),
            fp.getPreferencial()
        );
    }
}
