package com.comandadigital.entity;

import com.comandadigital.enums.StatusGeral;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "ingrediente")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ingrediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    /**
     * SKU (Stock Keeping Unit) — código único do ingrediente.
     * Usado para identificação no recebimento de compras e inventário.
     */
    @Column(unique = true, length = 50)
    private String sku;

    /**
     * Unidade de medida padrão: G, ML, UN, KG, L
     * Deve ser consistente com a ficha técnica e movimentações.
     */
    @Column(name = "unidade_medida", nullable = false, length = 10)
    private String unidadeMedida;

    @Column(name = "custo_unitario", nullable = false, precision = 10, scale = 4)
    private BigDecimal custoUnitario;

    /**
     * Quantidade mínima em estoque antes de gerar alerta (RF-032).
     * Usado pelo endpoint GET /api/admin/estoque/alertas.
     */
    @Column(name = "estoque_minimo", precision = 10, scale = 3)
    @Builder.Default
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusGeral status;

    @OneToMany(mappedBy = "ingrediente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FichaTecnicaItem> fichaTecnicaItens;

    @OneToMany(mappedBy = "ingrediente", fetch = FetchType.LAZY)
    private List<EstoqueMovimentacao> movimentacoes;
}
