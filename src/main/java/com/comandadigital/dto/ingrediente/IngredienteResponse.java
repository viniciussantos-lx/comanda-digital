package com.comandadigital.dto.ingrediente;

import com.comandadigital.entity.Ingrediente;
import com.comandadigital.enums.StatusGeral;

import java.math.BigDecimal;

public record IngredienteResponse(
    Long        id,
    String      nome,
    String      sku,
    String      unidadeMedida,
    BigDecimal  custoUnitario,
    BigDecimal  estoqueMinimo,
    StatusGeral status,

    /**
     * Saldo atual calculado (SUM entradas - SUM saídas).
     * Preenchido pelo Service ao montar a resposta.
     * Null quando retornado de listagens sem cálculo de saldo.
     */
    BigDecimal  saldoAtual,

    /**
     * true quando saldoAtual <= estoqueMinimo (RF-032).
     * Permite ao front-end exibir badge de alerta sem calcular.
     */
    boolean     alertaEstoqueBaixo
) {
    /**
     * Factory sem saldo — para listagens onde o saldo não é calculado.
     */
    public static IngredienteResponse from(Ingrediente i) {
        return new IngredienteResponse(
            i.getId(),
            i.getNome(),
            i.getSku(),
            i.getUnidadeMedida(),
            i.getCustoUnitario(),
            i.getEstoqueMinimo(),
            i.getStatus(),
            null,
            false
        );
    }

    /**
     * Factory com saldo — para tela de estoque e alertas.
     */
    public static IngredienteResponse from(Ingrediente i, BigDecimal saldo) {
        boolean alerta = saldo != null
            && i.getEstoqueMinimo() != null
            && saldo.compareTo(i.getEstoqueMinimo()) <= 0;

        return new IngredienteResponse(
            i.getId(),
            i.getNome(),
            i.getSku(),
            i.getUnidadeMedida(),
            i.getCustoUnitario(),
            i.getEstoqueMinimo(),
            i.getStatus(),
            saldo,
            alerta
        );
    }
}
