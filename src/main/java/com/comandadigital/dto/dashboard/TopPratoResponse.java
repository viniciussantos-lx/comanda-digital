package com.comandadigital.dto.dashboard;

import java.math.BigDecimal;

/**
 * Item do ranking dos 5 pratos mais vendidos (RF-035).
 * Retornado por GET /api/admin/dashboard/top-pratos.
 */
public record TopPratoResponse(
    Long       pratoId,
    String     pratoNome,
    String     fotoUrl,
    Long       totalVendido,
    BigDecimal faturamento,

    /** Posição no ranking (1 a 5) */
    Integer    posicao
) {}
