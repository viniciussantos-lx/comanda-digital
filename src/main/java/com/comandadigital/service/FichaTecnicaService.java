package com.comandadigital.service;

import com.comandadigital.dto.fichaTecnica.FichaTecnicaItemRequest;
import com.comandadigital.dto.fichaTecnica.FichaTecnicaRequest;
import com.comandadigital.dto.fichaTecnica.FichaTecnicaResponse;
import com.comandadigital.entity.*;
import com.comandadigital.exception.RecursoNaoEncontradoException;
import com.comandadigital.exception.RegraNegocioException;
import com.comandadigital.repository.FichaTecnicaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FichaTecnicaService {

    private static final BigDecimal LIMITE_FOOD_COST = new BigDecimal("35.00");

    private final FichaTecnicaRepository fichaTecnicaRepository;
    private final PratoService           pratoService;
    private final IngredienteService     ingredienteService;

    @Transactional
    public FichaTecnicaResponse salvar(FichaTecnicaRequest request) {
        Prato prato = pratoService.buscarEntidade(request.pratoId());

        if (fichaTecnicaRepository.existsByPratoId(request.pratoId())) {
            throw new RegraNegocioException(
                "Prato já possui ficha técnica. Use o endpoint de atualização."
            );
        }

        FichaTecnica ficha = FichaTecnica.builder()
            .prato(prato)
            .rendimento(request.rendimento())
            .modoPreparo(request.modoPreparo())
            .build();

        List<FichaTecnicaItem> itens = montarItens(request.itens(), ficha);
        ficha.setItens(itens);

        calcularCustos(ficha);
        alertarFoodCost(ficha, prato.getNome());

        return FichaTecnicaResponse.from(fichaTecnicaRepository.save(ficha));
    }

    @Transactional
    public FichaTecnicaResponse atualizar(Long pratoId, FichaTecnicaRequest request) {
        FichaTecnica ficha = fichaTecnicaRepository.findByPratoIdComItens(pratoId)
            .orElseThrow(() ->
                new RecursoNaoEncontradoException("Ficha Técnica do prato", pratoId));

        ficha.setRendimento(request.rendimento());
        ficha.setModoPreparo(request.modoPreparo());
        ficha.getItens().clear();
        ficha.getItens().addAll(montarItens(request.itens(), ficha));

        calcularCustos(ficha);
        alertarFoodCost(ficha, ficha.getPrato().getNome());

        return FichaTecnicaResponse.from(ficha);
    }

    public FichaTecnicaResponse buscarPorPrato(Long pratoId) {
        return FichaTecnicaResponse.from(
            fichaTecnicaRepository.findByPratoIdComItens(pratoId)
                .orElseThrow(() ->
                    new RecursoNaoEncontradoException("Ficha Técnica do prato", pratoId))
        );
    }

    /**
     * RF-034: food cost médio ponderado de todos os pratos ativos.
     * Usado pelo DashboardService.
     */
    @Transactional(readOnly = true)
    public BigDecimal calcularFoodCostMedio() {
        List<FichaTecnica> fichas = fichaTecnicaRepository
            .findAllByPratoStatus(
                com.comandadigital.enums.StatusPrato.ATIVO
            );

        if (fichas.isEmpty()) return BigDecimal.ZERO;

        BigDecimal soma = fichas.stream()
            .filter(ft -> ft.getFoodCostPercent() != null)
            .map(FichaTecnica::getFoodCostPercent)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        long count = fichas.stream()
            .filter(ft -> ft.getFoodCostPercent() != null)
            .count();

        return count == 0 ? BigDecimal.ZERO
            : soma.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    // ── Métodos privados ────────────────────────────────────────────────────

    private List<FichaTecnicaItem> montarItens(
            List<FichaTecnicaItemRequest> itensRequest, FichaTecnica ficha) {
        return itensRequest.stream().map(req -> {
            Ingrediente ingrediente = ingredienteService.buscarEntidade(req.ingredienteId());
            return FichaTecnicaItem.builder()
                .fichaTecnica(ficha)
                .ingrediente(ingrediente)
                .quantidade(req.quantidade())
                .fatorCorrecao(req.fatorCorrecao())
                .build();
        }).toList();
    }

    /**
     * Fórmula central (RF-012):
     * custo = SUM(qtd × fator_correcao × custo_unitario) / rendimento
     * food_cost% = (custo / preco_venda) × 100
     */
    private void calcularCustos(FichaTecnica ficha) {
        BigDecimal custoTotal = ficha.getItens().stream()
            .map(item -> item.getQuantidade()
                .multiply(item.getFatorCorrecao())
                .multiply(item.getIngrediente().getCustoUnitario()))
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(ficha.getRendimento(), 4, RoundingMode.HALF_UP);

        BigDecimal foodCost = custoTotal
            .divide(ficha.getPrato().getPrecoVenda(), 4, RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"))
            .setScale(2, RoundingMode.HALF_UP);

        ficha.setCustoTotal(custoTotal);
        ficha.setFoodCostPercent(foodCost);
    }

    /** RN-02: food cost > 35% → alerta no log, sem bloquear */
    private void alertarFoodCost(FichaTecnica ficha, String nomePrato) {
        if (ficha.getFoodCostPercent().compareTo(LIMITE_FOOD_COST) > 0) {
            log.warn(
                "[ALERTA FOOD COST] Prato '{}' com food cost de {}% (limite: {}%)",
                nomePrato, ficha.getFoodCostPercent(), LIMITE_FOOD_COST
            );
        }
    }
}
