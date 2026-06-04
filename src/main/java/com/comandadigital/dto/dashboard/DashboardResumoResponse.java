package com.comandadigital.dto.dashboard;

import java.math.BigDecimal;

/**
 * KPIs do dia para o dashboard (RF-034).
 * Calculados com queries no Repository, nunca no Controller.
 */
public record DashboardResumoResponse(

    /** Faturamento total do dia (SUM valor_total dos pedidos FINALIZADOS) */
    BigDecimal faturamentoDia,

    /** Total de pedidos criados hoje (todos os status exceto CANCELADO) */
    Long totalPedidosDia,

    /** Ticket médio = faturamentoDia / pedidosFinalizados */
    BigDecimal ticketMedio,

    /** Food cost médio ponderado de todos os pratos ativos */
    BigDecimal foodCostMedio,

    /** Pedidos aguardando confirmação (status RECEBIDO) */
    Long pedidosPendentes,

    /** Ingredientes abaixo do estoque mínimo */
    Long alertasEstoque
) {}
