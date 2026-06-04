package com.comandadigital.entity;

import com.comandadigital.enums.StatusPedidoCompra;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Pedido de compra enviado a um fornecedor (RF-024).
 *
 * Fluxo:
 *   RASCUNHO → ENVIADO → RECEBIDO
 *                      ↘ CANCELADO
 *
 * Ao mudar para RECEBIDO (RF-025):
 *   - Cria EntradaEstoque para cada item
 *   - Atualiza custo_unitario do ingrediente (RN-05)
 *   - Todo o processo em @Transactional no CompraService
 */
@Entity
@Table(name = "pedido_compra")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PedidoCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusPedidoCompra status;

    /**
     * Valor total calculado como SUM(item.subtotal).
     * Recalculado no CompraService sempre que itens são alterados.
     */
    @Column(name = "valor_total", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal valorTotal = BigDecimal.ZERO;

    /**
     * Usuário ADMIN ou GERENTE que criou o pedido.
     * Obrigatório para rastreabilidade (RF-033).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /**
     * Observações gerais para o fornecedor.
     * Ex: "Entregar entre 8h e 12h", "Avisar antes de vir".
     */
    @Column(length = 500)
    private String observacoes;

    /**
     * Data prevista de entrega informada pelo fornecedor.
     * Preenchida após envio do pedido.
     */
    @Column(name = "data_prevista_entrega")
    private LocalDateTime dataPrevistaEntrega;

    /**
     * Data em que a mercadoria foi efetivamente recebida.
     * Preenchida automaticamente ao registrar recebimento.
     */
    @Column(name = "data_recebimento")
    private LocalDateTime dataRecebimento;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /**
     * CASCADE ALL + orphanRemoval: ao deletar o pedido (rascunho),
     * os itens são removidos automaticamente.
     */
    @OneToMany(mappedBy = "pedidoCompra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoCompraItem> itens;
}
