package com.comandadigital.service;

import com.comandadigital.dto.estoque.EstoqueEntradaRequest;
import com.comandadigital.dto.estoque.EstoqueMovimentacaoResponse;
import com.comandadigital.dto.estoque.EstoqueSaidaManualRequest;
import com.comandadigital.dto.ingrediente.IngredienteResponse;
import com.comandadigital.entity.*;
import com.comandadigital.enums.MotivoMovimentacao;
import com.comandadigital.enums.TipoMovimentacao;
import com.comandadigital.exception.RegraNegocioException;
import com.comandadigital.repository.EstoqueMovimentacaoRepository;
import com.comandadigital.repository.IngredienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class EstoqueService {

    // Motivos permitidos somente para saída manual (RF-030)
    private static final Set<MotivoMovimentacao> MOTIVOS_SAIDA_MANUAL = Set.of(
        MotivoMovimentacao.DESPERDICIO,
        MotivoMovimentacao.VENCIMENTO,
        MotivoMovimentacao.QUEBRA,
        MotivoMovimentacao.USO_INTERNO,
        MotivoMovimentacao.AJUSTE
    );

    private final EstoqueMovimentacaoRepository movimentacaoRepository;
    private final IngredienteRepository         ingredienteRepository;
    private final IngredienteService            ingredienteService;
    private final FornecedorService             fornecedorService;

    // ── Entrada manual (recebimento de compra avulsa) ───────────────────────

    @Transactional
    public EstoqueMovimentacaoResponse registrarEntrada(
            EstoqueEntradaRequest request, Usuario usuarioLogado) {

        Ingrediente ingrediente = ingredienteService.buscarEntidade(request.ingredienteId());
        Fornecedor  fornecedor  = fornecedorService.buscarEntidade(request.fornecedorId());

        EstoqueMovimentacao mov = EstoqueMovimentacao.builder()
            .ingrediente(ingrediente)
            .fornecedor(fornecedor)
            .usuario(usuarioLogado)
            .tipo(TipoMovimentacao.ENTRADA)
            .motivo(MotivoMovimentacao.COMPRA)
            .quantidade(request.quantidade())
            .lote(request.lote())
            .validade(request.validade())
            .custoUnitario(request.custoUnitario())
            .observacao(request.observacao())
            .build();

        // Atualiza custo unitário do ingrediente com o valor desta compra (RN-05)
        if (request.custoUnitario() != null) {
            ingrediente.setCustoUnitario(request.custoUnitario());
        }

        return EstoqueMovimentacaoResponse.from(movimentacaoRepository.save(mov));
    }

    // ── Saída manual (perdas, desperdício, etc.) ────────────────────────────

    @Transactional
    public EstoqueMovimentacaoResponse registrarSaidaManual(
            EstoqueSaidaManualRequest request, Usuario usuarioLogado) {

        // Valida que o motivo é permitido para saída manual (RF-030)
        if (!MOTIVOS_SAIDA_MANUAL.contains(request.motivo())) {
            throw new RegraNegocioException(
                "Motivo inválido para saída manual. "
                + "Permitidos: DESPERDICIO, VENCIMENTO, QUEBRA, USO_INTERNO, AJUSTE."
            );
        }

        Ingrediente ingrediente = ingredienteService.buscarEntidade(request.ingredienteId());

        // Verifica se há estoque suficiente
        BigDecimal saldo = ingredienteRepository.calcularSaldoEstoque(ingrediente.getId());
        if (saldo.compareTo(request.quantidade()) < 0) {
            throw new RegraNegocioException(
                "Estoque insuficiente para saída manual do ingrediente '"
                + ingrediente.getNome() + "'. "
                + "Disponível: " + saldo + " " + ingrediente.getUnidadeMedida()
            );
        }

        EstoqueMovimentacao mov = EstoqueMovimentacao.builder()
            .ingrediente(ingrediente)
            .usuario(usuarioLogado)
            .tipo(TipoMovimentacao.SAIDA)
            .motivo(request.motivo())
            .quantidade(request.quantidade())
            .lote(request.lote())
            .validade(request.validade())
            .observacao(request.observacao())
            .build();

        return EstoqueMovimentacaoResponse.from(movimentacaoRepository.save(mov));
    }

    // ── Baixa automática ao confirmar pedido ────────────────────────────────

    /**
     * RF-017 / RN-03: baixa automática no estoque ao confirmar pedido.
     * Percorre todos os itens do pedido, e para cada item,
     * debita os ingredientes da ficha técnica × quantidade pedida.
     * Deve ser chamado dentro de @Transactional do PedidoService.
     */
    @Transactional
    public void baixaAutomatica(Pedido pedido, Usuario usuarioLogado) {
        for (PedidoItem pedidoItem : pedido.getItens()) {
            Prato prato = pedidoItem.getPrato();

            if (prato.getFichaTecnica() == null
                    || prato.getFichaTecnica().getItens() == null) {
                throw new RegraNegocioException(
                    "Prato '" + prato.getNome()
                    + "' não possui ficha técnica. Não é possível confirmar o pedido."
                );
            }

            for (FichaTecnicaItem fichaItem : prato.getFichaTecnica().getItens()) {
                BigDecimal qtdConsumida = fichaItem.getQuantidade()
                    .multiply(new BigDecimal(pedidoItem.getQuantidade()));

                EstoqueMovimentacao saida = EstoqueMovimentacao.builder()
                    .ingrediente(fichaItem.getIngrediente())
                    .pedido(pedido)
                    .usuario(usuarioLogado)
                    .tipo(TipoMovimentacao.SAIDA)
                    .motivo(MotivoMovimentacao.VENDA)
                    .quantidade(qtdConsumida)
                    .custoUnitario(fichaItem.getIngrediente().getCustoUnitario())
                    .observacao("Baixa automática — Pedido #" + pedido.getId())
                    .build();

                movimentacaoRepository.save(saida);
            }
        }
    }

    // ── Estorno ao cancelar pedido (RF-018) ─────────────────────────────────

    /**
     * RF-018: ao cancelar pedido, cria movimentações ESTORNO
     * para reverter todas as saídas geradas pela confirmação.
     * Chamado pelo PedidoService dentro do mesmo @Transactional.
     */
    @Transactional
    public void estornarEstoque(Pedido pedido, Usuario usuarioLogado) {
        List<EstoqueMovimentacao> saidas =
            movimentacaoRepository.findSaidasByPedidoId(pedido.getId());

        for (EstoqueMovimentacao saida : saidas) {
            EstoqueMovimentacao estorno = EstoqueMovimentacao.builder()
                .ingrediente(saida.getIngrediente())
                .pedido(pedido)
                .usuario(usuarioLogado)
                .tipo(TipoMovimentacao.ESTORNO)
                .motivo(MotivoMovimentacao.ESTORNO)
                .quantidade(saida.getQuantidade())
                .custoUnitario(saida.getCustoUnitario())
                .observacao("Estorno — Cancelamento do Pedido #" + pedido.getId())
                .build();

            movimentacaoRepository.save(estorno);
        }
    }

    // ── Verificação de disponibilidade antes do pedido ──────────────────────

    /**
     * RN-03: verifica estoque para todos os itens antes de criar o pedido.
     * Lança RegraNegocioException se algum ingrediente estiver insuficiente.
     */
    public void verificarDisponibilidade(List<PedidoItem> itens) {
        for (PedidoItem pedidoItem : itens) {
            Prato prato = pedidoItem.getPrato();
            if (prato.getFichaTecnica() == null) continue;

            for (FichaTecnicaItem fichaItem : prato.getFichaTecnica().getItens()) {
                Ingrediente ing = fichaItem.getIngrediente();
                BigDecimal saldo     = ingredienteRepository.calcularSaldoEstoque(ing.getId());
                BigDecimal necessario = fichaItem.getQuantidade()
                    .multiply(new BigDecimal(pedidoItem.getQuantidade()));

                if (saldo.compareTo(necessario) < 0) {
                    throw new RegraNegocioException(
                        "Estoque insuficiente do ingrediente '" + ing.getNome() + "'. "
                        + "Disponível: " + saldo + " " + ing.getUnidadeMedida()
                        + " | Necessário: " + necessario + " " + ing.getUnidadeMedida()
                    );
                }
            }
        }
    }

    // ── Saldo e alertas ─────────────────────────────────────────────────────

    public BigDecimal buscarSaldo(Long ingredienteId) {
        ingredienteService.buscarEntidade(ingredienteId);
        return ingredienteRepository.calcularSaldoEstoque(ingredienteId);
    }

    /** RF-032: ingredientes abaixo do estoque mínimo */
    public List<IngredienteResponse> listarAlertas() {
        return ingredienteRepository.findIngredientesAbaixoMinimo().stream()
            .map(i -> {
                BigDecimal saldo = ingredienteRepository.calcularSaldoEstoque(i.getId());
                return IngredienteResponse.from(i, saldo);
            })
            .toList();
    }

    /** RF-031: saldo de todos os ingredientes ativos */
    public List<IngredienteResponse> listarSaldoGeral() {
        return ingredienteRepository.findAllByStatus(
                com.comandadigital.enums.StatusGeral.ATIVO,
                org.springframework.data.domain.Pageable.unpaged()
            )
            .stream()
            .map(i -> {
                BigDecimal saldo = ingredienteRepository.calcularSaldoEstoque(i.getId());
                return IngredienteResponse.from(i, saldo);
            })
            .toList();
    }

    /** RF-033: histórico paginado de movimentações por ingrediente */
    public Page<EstoqueMovimentacaoResponse> historicoPorIngrediente(
            Long ingredienteId, Pageable pageable) {
        ingredienteService.buscarEntidade(ingredienteId);
        return movimentacaoRepository
            .findAllByIngredienteIdOrderByCriadoEmDesc(ingredienteId, pageable)
            .map(EstoqueMovimentacaoResponse::from);
    }
}
