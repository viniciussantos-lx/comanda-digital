package com.comandadigital.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "ficha_tecnica")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FichaTecnica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prato_id", nullable = false, unique = true)
    private Prato prato;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal rendimento;

    /**
     * Instruções passo a passo de preparo (RF-014).
     * Campo de texto livre para o cozinheiro consultar.
     * Ex: "1. Temperar o frango... 2. Grelhar por 8 min..."
     */
    @Column(name = "modo_preparo", columnDefinition = "TEXT")
    private String modoPreparo;

    @Column(name = "custo_total", precision = 10, scale = 4)
    private BigDecimal custoTotal;

    @Column(name = "food_cost_percent", precision = 5, scale = 2)
    private BigDecimal foodCostPercent;

    @OneToMany(mappedBy = "fichaTecnica", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FichaTecnicaItem> itens;
}
