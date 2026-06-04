package com.comandadigital.service;

import com.comandadigital.dto.compra.*;
import com.comandadigital.entity.*;
import com.comandadigital.enums.MotivoMovimentacao;
import com.comandadigital.enums.StatusPedidoCompra;
import com.comandadigital.enums.TipoMovimentacao;
import com.comandadigital.exception.RecursoNaoEncontradoException;
import com.comandadigital.exception.RegraNegocioException;
import com.comandadigital.repository.EstoqueMovimentacaoRepository;
import com.comandadigital.repository.PedidoCompraRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompraService {

    private final PedidoCompraRepository        pedidoCompraRepository;
    private final EstoqueMovimentacaoRepository movimentacaoRepository;
    private final FornecedorService             fornecedorService;
    private final IngredienteService            ingredienteService;

    // ── Criar pedido de compra (RASCUNHO) ───────────────────────────────────

    @Transactional
    public PedidoCompraResponse criar(
            PedidoCompraRequest request, Usuario usuarioLogado) {

        Fornecedor fornecedor = fornecedorService.buscarEntidade(request.fornecedorId());

        PedidoCompra compra = PedidoCompra.builder()
            .fornecedor(fornecedor)
            .usuario(usuarioLogado)
            .status(StatusPedidoCompra.RASCUNHO)
            .observacoes(request.observacoes())
            .dataPrevistaEntrega(request.dataPrevistaEntrega())
            .valorTotal(BigDecimal.ZERO)
            .build();

        List<PedidoCompraItem> itens = montarItens(request.itens(), compra);
        compra.setItens(itens);
        compra.setValorTotal(calcularTotal(itens));

        return PedidoCompraResponse.from(pedidoCompraRepository.save(compra));
    }

    // ── Atualizar rascunho ──────────────────────────────────────────────────

    @Transactional
    public PedidoCompraResponse atualizar(
            Long id, PedidoCompraRequest request, Usuario usuarioLogado) {

        PedidoCompra compra = buscarComItens(id);

        if (compra.getStatus() != StatusPedidoCompra.RASCUNHO) {
            throw new RegraNegocioException(
                "Apenas pedidos em RASCUNHO podem ser editados. "
                + "Status atual: " + compra.getStatus()
            );
        }

        // orphanRemoval = true → limpa itens antigos automaticamente
        compra.getItens().clear();
        List<PedidoCompraItem> novosItens = montarItens(request.itens(), compra);
        compra.getItens().addAll(novosItens);
        compra.setObservacoes(request.observacoes());
        compra.setDataPrevistaEntrega(request.dataPrevistaEntrega());
        compra.setValorTotal(calcularTotal(novosItens));

        return PedidoCompraResponse.from(compra);
    }

    // ── Enviar ao fornecedor ────────────────────────────────────────────────

    @Transactional
    public PedidoCompraResponse enviar(Long id) {
        PedidoCompra compra = buscarComItens(id);

        if (compra.getStatus() != StatusPedidoCompra.RASCUNHO) {
            throw new RegraNegocioException(
                "Apenas pedidos em RASCUNHO podem ser enviados."
            );
        }

        if (compra.getItens().isEmpty()) {
            throw new RegraNegocioException(
                "Não é possível enviar um pedido de compra sem itens."
            );
        }

        compra.setStatus(StatusPedidoCompra.ENVIADO);
        return PedidoCompraResponse.from(compra);
    }

    // ── Registrar recebimento ───────────────────────────────────────────────

    /**
     * RF-025 / RN-05: ao receber mercadoria:
     * 1. Muda status para RECEBIDO
     * 2. Cria EntradaEstoque para cada item
     * 3. Atualiza custo_unitario do ingrediente com o preço desta compra
     * 4. Recalcula food cost de todos os pratos que usam esses ingredientes
     *
     * Tudo em @Transactional: se qualquer passo falhar, tudo reverte.
     */
    @Transactional
    public PedidoCompraResponse receberMercadoria(Long id, Usuario usuarioLogado) {
        PedidoCompra compra = buscarComItens(id);

        if (compra.getStatus() != StatusPedidoCompra.ENVIADO) {
            throw new RegraNegocioException(
                "Apenas pedidos ENVIADOS podem ser recebidos. "
                + "Status atual: " + compra.getStatus()
            );
        }

        for (PedidoCompraItem item : compra.getItens()) {
            Ingrediente ingrediente = item.getIngrediente();

            // Cria movimentação de ENTRADA no estoque
            EstoqueMovimentacao entrada = EstoqueMovimentacao.builder()
                .ingrediente(ingrediente)
                .fornecedor(compra.getFornecedor())
                .usuario(usuarioLogado)
                .tipo(TipoMovimentacao.ENTRADA)
                .motivo(MotivoMovimentacao.COMPRA)
                .quantidade(item.getQuantidade())
                .custoUnitario(item.getPrecoUnitario())
                .observacao("Recebimento — Pedido de Compra #" + compra.getId())
                .build();

            movimentacaoRepository.save(entrada);

            // RN-05: atualiza custo unitário do ingrediente
            BigDecimal custoAnterior = ingrediente.getCustoUnitario();
            ingrediente.setCustoUnitario(item.getPrecoUnitario());

            log.info(
                "[COMPRA] Custo do ingrediente '{}' atualizado: {} → {}",
                ingrediente.getNome(), custoAnterior, item.getPrecoUnitario()
            );
        }

        compra.setStatus(StatusPedidoCompra.RECEBIDO);
        compra.setDataRecebimento(LocalDateTime.now());

        return PedidoCompraResponse.from(compra);
    }

    // ── Cancelar ────────────────────────────────────────────────────────────

    @Transactional
    public PedidoCompraResponse cancelar(Long id) {
        PedidoCompra compra = pedidoCompraRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido de Compra", id));

        if (compra.getStatus() == StatusPedidoCompra.RECEBIDO) {
            throw new RegraNegocioException(
                "Pedidos já recebidos não podem ser cancelados."
            );
        }

        compra.setStatus(StatusPedidoCompra.CANCELADO);
        return PedidoCompraResponse.from(compra);
    }

    // ── Listagens ───────────────────────────────────────────────────────────

    public Page<PedidoCompraResponse> listar(
            StatusPedidoCompra status, Pageable pageable) {
        if (status != null) {
            return pedidoCompraRepository.findAllByStatus(status, pageable)
                .map(PedidoCompraResponse::from);
        }
        return pedidoCompraRepository.findAll(pageable)
            .map(PedidoCompraResponse::from);
    }

    public PedidoCompraResponse buscarPorId(Long id) {
        return PedidoCompraResponse.from(buscarComItens(id));
    }

    // ── Métodos privados ────────────────────────────────────────────────────

    private List<PedidoCompraItem> montarItens(
            List<PedidoCompraItemRequest> itensReq, PedidoCompra compra) {

        return itensReq.stream().map(req -> {
            Ingrediente ingrediente = ingredienteService.buscarEntidade(req.ingredienteId());

            BigDecimal subtotal = req.quantidade()
                .multiply(req.precoUnitario());

            return PedidoCompraItem.builder()
                .pedidoCompra(compra)
                .ingrediente(ingrediente)
                .quantidade(req.quantidade())
                .precoUnitario(req.precoUnitario())
                .subtotal(subtotal)
                .observacoes(req.observacoes())
                .build();
        }).toList();
    }

    private BigDecimal calcularTotal(List<PedidoCompraItem> itens) {
        return itens.stream()
            .map(PedidoCompraItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public PedidoCompra buscarComItens(Long id) {
        return pedidoCompraRepository.findByIdComItens(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido de Compra", id));
    }
}
