package com.comandadigital.dto.prato;

import com.comandadigital.dto.categoria.CategoriaResponse;
import com.comandadigital.entity.Prato;
import com.comandadigital.enums.StatusPrato;

import java.math.BigDecimal;

public record PratoResponse(
    Long              id,
    String            nome,
    String            descricao,
    String            fotoUrl,
    BigDecimal        precoVenda,
    Integer           tempoPreparoMin,
    StatusPrato       status,
    CategoriaResponse categoria,
    BigDecimal        foodCostPercent,

    /**
     * true quando foodCostPercent > 35% (RN-02).
     * Sinaliza ao front-end para exibir badge de alerta.
     */
    boolean           alertaFoodCost
) {
    public static PratoResponse from(Prato p) {
        BigDecimal fc = (p.getFichaTecnica() != null)
            ? p.getFichaTecnica().getFoodCostPercent()
            : null;

        boolean alerta = fc != null
            && fc.compareTo(new BigDecimal("35.00")) > 0;

        return new PratoResponse(
            p.getId(),
            p.getNome(),
            p.getDescricao(),
            p.getFotoUrl(),
            p.getPrecoVenda(),
            p.getTempoPreparoMin(),
            p.getStatus(),
            CategoriaResponse.from(p.getCategoria()),
            fc,
            alerta
        );
    }
}
