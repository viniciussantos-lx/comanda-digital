package com.comandadigital.entity;

import com.comandadigital.enums.MotivoMovimentacao;
import com.comandadigital.enums.TipoMovimentacao;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "estoque_movimentacao")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EstoqueMovimentacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;

    /**
     * Preenchido em ENTRADA (compra de fornecedor).
     * NULL em SAIDA automática de pedido ou saída manual.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;

    /**
     * Referência ao pedido do cliente que gerou a baixa.
     * Preenchido em SAIDA tipo VENDA e em ESTORNO.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    /**
     * Usuário que registrou a movimentação (RF-033).
     * Para rastreabilidade de quem fez ajustes manuais.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimentacao tipo;

    /**
     * Motivo detalhado da movimentação (RF-030).
     * Obrigatório para saídas manuais.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MotivoMovimentacao motivo;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantidade;

    /**
     * Número do lote do produto recebido (RF-028).
     * Importante para rastreabilidade em caso de recall.
     */
    @Column(length = 100)
    private String lote;

    /**
     * Data de validade do lote recebido (RF-028).
     * Permite controle de vencimento e alertas futuros.
     */
    private LocalDate validade;

    /**
     * Custo unitário no momento da movimentação.
     * Preserva histórico mesmo que o custo atual mude.
     */
    @Column(name = "custo_unitario", precision = 10, scale = 4)
    private BigDecimal custoUnitario;

    @Column(length = 300)
    private String observacao;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;
}
