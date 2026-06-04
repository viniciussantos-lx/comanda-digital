package com.comandadigital.dto.fichaTecnica;

import com.comandadigital.entity.FichaTecnica;

import java.math.BigDecimal;
import java.util.List;

public record FichaTecnicaResponse(
    Long                           id,
    Long                           pratoId,
    String                         pratoNome,
    BigDecimal                     rendimento,
    String                         modoPreparo,
    BigDecimal                     custoTotal,
    BigDecimal                     foodCostPercent,
    boolean                        alertaFoodCost,
    List<FichaTecnicaItemResponse> itens
) {
    public static FichaTecnicaResponse from(FichaTecnica ft) {
        List<FichaTecnicaItemResponse> itensDto = ft.getItens().stream()
            .map(FichaTecnicaItemResponse::from)
            .toList();

        boolean alerta = ft.getFoodCostPercent() != null
            && ft.getFoodCostPercent().compareTo(new BigDecimal("35.00")) > 0;

        return new FichaTecnicaResponse(
            ft.getId(),
            ft.getPrato().getId(),
            ft.getPrato().getNome(),
            ft.getRendimento(),
            ft.getModoPreparo(),
            ft.getCustoTotal(),
            ft.getFoodCostPercent(),
            alerta,
            itensDto
        );
    }
}
