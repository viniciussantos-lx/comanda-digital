package com.comandadigital.controller;

import com.comandadigital.dto.dashboard.DashboardResumoResponse;
import com.comandadigital.dto.dashboard.TopPratoResponse;
import com.comandadigital.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * GET /api/admin/dashboard/resumo
     * KPIs do dia (RF-034):
     *   - Faturamento total dos pedidos FINALIZADOS hoje
     *   - Total de pedidos criados hoje (exceto cancelados)
     *   - Ticket médio
     *   - Food cost médio dos pratos ativos
     *   - Pedidos aguardando confirmação (RECEBIDO)
     *   - Ingredientes abaixo do estoque mínimo
     */
    @GetMapping("/resumo")
    public DashboardResumoResponse resumo() {
        return dashboardService.resumoDia();
    }

    /**
     * GET /api/admin/dashboard/top-pratos
     * Top 5 pratos mais vendidos (RF-035).
     * Período selecionável: ?inicio=2024-01-01T00:00&fim=2024-01-31T23:59
     * Sem período → considera todo o histórico.
     * Retorna ranking com posição, nome, foto, qtd vendida e faturamento.
     */
    @GetMapping("/top-pratos")
    public List<TopPratoResponse> topPratos(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fim) {
        return dashboardService.topPratos(inicio, fim);
    }
}
