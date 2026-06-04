package com.comandadigital.entity;

import com.comandadigital.enums.StatusPrato;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "prato")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Prato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    /**
     * URL da foto do prato exibida no cardápio público (RF-010).
     * Pode ser uma URL externa (CDN) ou caminho relativo.
     */
    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    @Column(name = "preco_venda", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoVenda;

    /**
     * Tempo estimado de preparo em minutos (RF-010).
     * Exibido no detalhe do prato no cardápio (RF-002).
     */
    @Column(name = "tempo_preparo_min")
    private Integer tempoPreparoMin;

    /**
     * ATIVO   → visível no cardápio
     * PAUSADO → oculto temporariamente (ex: ingrediente em falta)
     * INATIVO → desativado (soft delete)
     * Regra RN-01: só ativa com ficha técnica cadastrada.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusPrato status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @OneToOne(mappedBy = "prato", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private FichaTecnica fichaTecnica;
}
