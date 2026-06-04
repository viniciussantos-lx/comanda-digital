package com.comandadigital.dto.estoque;

import com.comandadigital.enums.MotivoMovimentacao;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Body do endpoint POST /api/admin/estoque/movimentacao (RF-030).
 * Motivos permitidos para saída manual: DESPERDICIO, VENCIMENTO, QUEBRA, USO_INTERNO.
 */
public record EstoqueSaidaManualRequest(

    @NotNull(message = "Ingrediente é obrigatório")
    Long ingredienteId,

    @NotNull(message = "Quantidade é obrigatória")
    @DecimalMin(value = "0.001", message = "Quantidade deve ser maior que zero")
    BigDecimal quantidade,

    /**
     * Motivo obrigatório para rastreabilidade (RF-030).
     * Apenas motivos de saída manual são aceitos:
     * DESPERDICIO, VENCIMENTO, QUEBRA, USO_INTERNO.
     * VENDA e COMPRA são gerados automaticamente pelo sistema.
     */
    @NotNull(message = "Motivo é obrigatório")
    MotivoMovimentacao motivo,

    @Size(max = 300)
    String observacao,

    String lote,

    LocalDate validade
) {}
