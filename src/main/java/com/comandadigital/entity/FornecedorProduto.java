package com.comandadigital.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Catálogo de produtos por fornecedor (RF-022).
 *
 * Representa o vínculo N:N entre Fornecedor e Ingrediente,
 * enriquecido com preço praticado e unidade de venda.
 *
 * Um mesmo ingrediente pode ser comprado de vários fornecedores
 * com preços diferentes — base da cotação comparativa (RF-023).
 *
 * Exemplo:
 *   Fornecedor "FrioCerto"  → Frango peito → R$ 17,50/KG
 *   Fornecedor "Açougue BC" → Frango peito → R$ 18,90/KG
 */
@Entity
@Table(
    name = "fornecedor_produto",
    uniqueConstraints = {
        // Um fornecedor não pode ter o mesmo ingrediente cadastrado duas vezes
        @UniqueConstraint(
            name = "uq_fornecedor_ingrediente",
            columnNames = {"fornecedor_id", "ingrediente_id"}
        )
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FornecedorProduto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;

    /**
     * Preço praticado por este fornecedor para este ingrediente.
     * 4 casas decimais para precisão no cálculo de food cost.
     * Atualizado automaticamente ao receber uma compra (RN-05).
     */
    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal preco;

    /**
     * Unidade de venda do fornecedor.
     * Pode diferir da unidade padrão do ingrediente.
     * Ex: ingrediente em KG, fornecedor vende em caixas de 10KG.
     */
    @Column(name = "unidade_venda", nullable = false, length = 20)
    private String unidadeVenda;

    /**
     * Prazo de entrega estimado em dias úteis.
     * Informação de apoio para o planejamento de compras.
     */
    @Column(name = "prazo_entrega_dias")
    private Integer prazoEntregaDias;

    /**
     * Indica se este é o fornecedor preferencial para este ingrediente.
     * Útil para sugestão automática de fornecedor ao criar pedido de compra.
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean preferencial = false;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;
}
