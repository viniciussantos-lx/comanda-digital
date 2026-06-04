package com.comandadigital.service;

import com.comandadigital.dto.pedido.PedidoCancelamentoRequest;
import com.comandadigital.dto.pedido.PedidoItemRequest;
import com.comandadigital.dto.pedido.PedidoRequest;
import com.comandadigital.dto.pedido.PedidoResponse;
import com.comandadigital.entity.*;
import com.comandadigital.enums.PerfilUsuario;
import com.comandadigital.enums.StatusPedido;
import com.comandadigital.enums.StatusPrato;
import com.comandadigital.exception.RecursoNaoEncontradoException;
import com.comandadigital.exception.RegraNegocioException;
import com.comandadigital.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioService   usuarioService;
    private final PratoService     pratoService;
    private final EstoqueService   estoqueService;

    /**
     * Transições de status válidas no fluxo de pedidos.
     * Qualquer transição fora deste mapa é rejeitada com 422.
     */
    private static final Map<StatusPedido, Set<StatusPedido>> TRANSICOES_VALIDAS = Map.of(
        StatusPedido.RECEBIDO,     Set.of(StatusPedido.CONFIRMADO, StatusPedido.CANCELADO),
        StatusPedido.CONFIRMADO,   Set.of(StatusPedido.EM_PREPARO, StatusPedido.CANCELADO),
        StatusPedido.EM_PREPARO,   Set.of(StatusPedido.PRONTO,     StatusPedido.CANCELADO),
        StatusPedido.PRONTO,       Set.of(StatusPedido.SAIU_ENTREGA),
        StatusPedido.SAIU_ENTREGA, Set.of(StatusPedido.FINALIZADO),
        StatusPedido.FINALIZADO,   Set.of(),
        StatusPedido.CANCELADO,    Set.of()
    );

    // ── Criar pedido ────────────────────────────────────────────────────────

    @Transactional
    public PedidoResponse criar(PedidoRequest request, Long usuarioId) {
        Usuario usuario = usuarioService.buscarEntidade(usuarioId);
        List<PedidoItem> itens = montarItens(request.itens());

        // RN-03: verifica estoque antes de aceitar
        estoqueService.verificarDisponibilidade(itens);

        BigDecimal valorTotal = itens.stream()
            .map(PedidoItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Pedido pedido = Pedido.builder()
            .usuario(usuario)
            .status(StatusPedido.RECEBIDO)
            .valorTotal(valorTotal)
            .enderecoEntrega(request.enderecoEntrega())
            .observacoes(request.observacoes())
            .build();

        itens.forEach(item -> item.setPedido(pedido));
        pedido.setItens(itens);

        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    // ── Avançar status ──────────────────────────────────────────────────────

    /**
     * Avança o status do pedido no fluxo.
     * Regras aplicadas:
     * - Transições inválidas → 422
     * - Baixa automática de estoque ao confirmar (RF-017)
     * - Cancelamento após EM_PREPARO exige ADMIN/GERENTE (RN-04)
     */
    @Transactional
    public PedidoResponse avancarStatus(
            Long pedidoId, StatusPedido novoStatus, Usuario usuarioLogado) {

        Pedido pedido = buscarComItens(pedidoId);
        StatusPedido statusAtual = pedido.getStatus();

        validarTransicao(statusAtual, novoStatus, pedidoId);

        // RN-04: cancelamento após EM_PREPARO exige ADMIN ou GERENTE
        if (novoStatus == StatusPedido.CANCELADO
                && statusAtual == StatusPedido.EM_PREPARO
                && !isAdminOuGerente(usuarioLogado)) {
            throw new RegraNegocioException(
                "Cancelamento após EM_PREPARO exige perfil ADMIN ou GERENTE."
            );
        }

        // RF-017: baixa automática ao confirmar
        if (novoStatus == StatusPedido.CONFIRMADO) {
            estoqueService.baixaAutomatica(pedido, usuarioLogado);
        }

        pedido.setStatus(novoStatus);
        return PedidoResponse.from(pedido);
    }

    // ── Cancelar com motivo (RF-018) ────────────────────────────────────────

    /**
     * Cancelamento com motivo obrigatório.
     * Se o pedido estava CONFIRMADO (estoque já foi baixado),
     * faz o estorno automático das movimentações (RF-018).
     */
    @Transactional
    public PedidoResponse cancelar(
            Long pedidoId,
            PedidoCancelamentoRequest request,
            Usuario usuarioLogado) {

        Pedido pedido = buscarComItens(pedidoId);
        StatusPedido statusAtual = pedido.getStatus();

        // Só pode cancelar se não estiver finalizado ou já cancelado
        if (statusAtual == StatusPedido.FINALIZADO
                || statusAtual == StatusPedido.CANCELADO) {
            throw new RegraNegocioException(
                "Pedido #" + pedidoId + " não pode ser cancelado no status: " + statusAtual
            );
        }

        // RN-04: após EM_PREPARO somente ADMIN/GERENTE
        if (statusAtual == StatusPedido.EM_PREPARO
                && !isAdminOuGerente(usuarioLogado)) {
            throw new RegraNegocioException(
                "Cancelamento após EM_PREPARO exige perfil ADMIN ou GERENTE."
            );
        }

        // RF-018: se já havia baixa de estoque (status >= CONFIRMADO), faz estorno
        boolean estoqueJaBaixado = statusAtual == StatusPedido.CONFIRMADO
            || statusAtual == StatusPedido.EM_PREPARO
            || statusAtual == StatusPedido.PRONTO;

        if (estoqueJaBaixado) {
            estoqueService.estornarEstoque(pedido, usuarioLogado);
        }

        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.setMotivoCancelamento(request.motivo());

        return PedidoResponse.from(pedido);
    }

    // ── Listagens ───────────────────────────────────────────────────────────

    public Page<PedidoResponse> listarDoCliente(Long usuarioId, Pageable pageable) {
        return pedidoRepository
            .findAllByUsuarioIdOrderByCriadoEmDesc(usuarioId, pageable)
            .map(PedidoResponse::from);
    }

    public Page<PedidoResponse> listarComFiltros(
            StatusPedido status,
            LocalDateTime inicio,
            LocalDateTime fim,
            Pageable pageable) {
        return pedidoRepository
            .findAllComFiltros(status, inicio, fim, pageable)
            .map(PedidoResponse::from);
    }

    public PedidoResponse buscarPorId(Long id) {
        return PedidoResponse.from(buscarComItens(id));
    }

    /** Apenas o status — endpoint leve para o cliente acompanhar (RF-007) */
    public StatusPedido buscarStatus(Long id) {
        return buscarComItens(id).getStatus();
    }

    // ── Métodos privados ────────────────────────────────────────────────────

    private List<PedidoItem> montarItens(List<PedidoItemRequest> itensRequest) {
        return itensRequest.stream().map(itemReq -> {
            Prato prato = pratoService.buscarEntidade(itemReq.pratoId());

            // RN-09: apenas pratos ATIVO aparecem no pedido
            if (prato.getStatus() != StatusPrato.ATIVO) {
                throw new RegraNegocioException(
                    "Prato '" + prato.getNome() + "' não está disponível no momento."
                );
            }

            BigDecimal precoUnitario = prato.getPrecoVenda();
            BigDecimal subtotal      = precoUnitario
                .multiply(new BigDecimal(itemReq.quantidade()));

            return PedidoItem.builder()
                .prato(prato)
                .quantidade(itemReq.quantidade())
                .precoUnitario(precoUnitario)
                .subtotal(subtotal)
                .observacoes(itemReq.observacoes())
                .build();
        }).toList();
    }

    private void validarTransicao(
            StatusPedido atual, StatusPedido novo, Long pedidoId) {
        Set<StatusPedido> permitidos =
            TRANSICOES_VALIDAS.getOrDefault(atual, Set.of());

        if (!permitidos.contains(novo)) {
            throw new RegraNegocioException(
                "Transição inválida para pedido #" + pedidoId
                + ": " + atual + " → " + novo
                + ". Permitidas: " + permitidos
            );
        }
    }

    private boolean isAdminOuGerente(Usuario usuario) {
        return usuario.getPerfil() == PerfilUsuario.ADMIN
            || usuario.getPerfil() == PerfilUsuario.GERENTE;
    }

    public Pedido buscarComItens(Long id) {
        return pedidoRepository.findByIdComItens(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
    }
}
