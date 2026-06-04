package com.comandadigital.service;

import com.comandadigital.dto.dashboard.DashboardResumoResponse;
import com.comandadigital.dto.dashboard.TopPratoResponse;
import com.comandadigital.enums.StatusPedido;
import com.comandadigital.repository.IngredienteRepository;
import com.comandadigital.repository.PedidoItemRepository;
import com.comandadigital.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PedidoRepository     pedidoRepository;
    private final PedidoItemRepository pedidoItemRepository;
    private final IngredienteRepository ingredienteRepository;
    private final FichaTecnicaService  fichaTecnicaService;

    /**
     * RF-034: KPIs do dia.
     * Todas as queries são feitas no Repository — não no Controller.
     */
    @Transactional(readOnly = true)
    public DashboardResumoResponse resumoDia() {
        LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
        LocalDateTime fimDia    = LocalDate.now().atTime(LocalTime.MAX);

        BigDecimal faturamento = pedidoRepository
            .calcularFaturamento(inicioDia, fimDia);

        Long totalPedidos = pedidoRepository
            .contarPedidosDia(inicioDia, fimDia);

        // Ticket médio = faturamento / pedidos finalizados no dia
        BigDecimal ticketMedio = (faturamento.compareTo(BigDecimal.ZERO) > 0
                && totalPedidos > 0)
            ? faturamento.divide(
                BigDecimal.valueOf(totalPedidos), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        // Food cost médio de todos os pratos ativos
        BigDecimal foodCostMedio = fichaTecnicaService.calcularFoodCostMedio();

        // Pedidos aguardando confirmação (status RECEBIDO)
        Long pendentes = pedidoRepository.countByStatus(StatusPedido.RECEBIDO);

        // Alertas de estoque baixo
        Long alertasEstoque = ingredienteRepository.countIngredientesAbaixoMinimo();

        return new DashboardResumoResponse(
            faturamento,
            totalPedidos,
            ticketMedio,
            foodCostMedio,
            pendentes,
            alertasEstoque
        );
    }

    /**
     * RF-035: Top 5 pratos mais vendidos.
     * Período selecionável — null para considerar todo o histórico.
     */
    @Transactional(readOnly = true)
    public List<TopPratoResponse> topPratos(
            LocalDateTime inicio, LocalDateTime fim) {

        List<Object[]> resultados = pedidoItemRepository.findTopPratos(inicio, fim);
        List<TopPratoResponse> top = new ArrayList<>();

        for (int i = 0; i < resultados.size(); i++) {
            Object[] row = resultados.get(i);
            top.add(new TopPratoResponse(
                ((Number) row[0]).longValue(),   // pratoId
                (String)  row[1],                // pratoNome
                (String)  row[2],                // fotoUrl
                ((Number) row[3]).longValue(),   // totalVendido
                (BigDecimal) row[4],             // faturamento
                i + 1                            // posição no ranking
            ));
        }

        return top;
    }
}
