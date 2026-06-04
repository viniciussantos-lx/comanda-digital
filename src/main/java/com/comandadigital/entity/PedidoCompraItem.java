package com.comandadigital.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Item de um pedido de compra (RF-024).
 *
 * Cada item referencia um ingrediente, com a quantidade
 * solicitada e o preço negociado para esta compra.
 *
 * O precoUnitario aqui é o preço acordado para ESTA compra,
 * que pode diferir do preço cadastrado em FornecedorProduto
 * (ex: desconto por volume negociado pontualmente).
 *
 * Ao receber (RF-025), o custo_unitario do Ingrediente
 * é atualizado com o precoUnitario desta compra (RN-05).
 */
@Entity
@Table(name = "pedido_compra_item")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PedidoCompraItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_compra_id", nullable = false)
    private PedidoCompra pedidoCompra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;

    /**
     * Quantidade solicitada na unidade padrão do ingrediente.
     */
    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantidade;

    /**
     * Preço unitário acordado para esta compra.
     * Pode ser diferente do preço padrão do fornecedor.
     * Usado para atualizar custo_unitario ao receber (RN-05).
     */
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 4)
    private BigDecimal precoUnitario;

    /**
     * Subtotal calculado: quantidade * precoUnitario.
     * Calculado no CompraService, não no Controller.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    /**
     * Observação específica para este item.
     * Ex: "Somente se disponível fresco", "Aceitar substituto X".
     */
    @Column(length = 300)
    private String observacoes;
}
