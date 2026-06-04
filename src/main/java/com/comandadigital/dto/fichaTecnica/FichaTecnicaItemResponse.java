package com.comandadigital.dto.fichaTecnica;
import com.comandadigital.entity.FichaTecnicaItem;
import java.math.BigDecimal;
public record FichaTecnicaItemResponse(Long id, Long ingredienteId, String ingredienteNome, String unidadeMedida, BigDecimal quantidade, BigDecimal fatorCorrecao, BigDecimal custoUnitario, BigDecimal custoItem) {
    public static FichaTecnicaItemResponse from(FichaTecnicaItem i) {
        BigDecimal custo = i.getQuantidade().multiply(i.getFatorCorrecao()).multiply(i.getIngrediente().getCustoUnitario());
        return new FichaTecnicaItemResponse(i.getId(), i.getIngrediente().getId(), i.getIngrediente().getNome(), i.getIngrediente().getUnidadeMedida(), i.getQuantidade(), i.getFatorCorrecao(), i.getIngrediente().getCustoUnitario(), custo);
    }
}
