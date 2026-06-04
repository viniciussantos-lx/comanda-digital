package com.comandadigital.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Item de uma ficha técnica — representa um ingrediente com quantidade
 * e fator de correção dentro da receita de um prato.
 *
 * Campos usados em outros arquivos:
 *   getId()            — FichaTecnicaItemResponse.from()
 *   getQuantidade()    — FichaTecnicaService (calcularCustos), EstoqueService (baixaAutomatica, verificarDisponibilidade)
 *   getFatorCorrecao() — FichaTecnicaService (calcularCustos), FichaTecnicaItemResponse.from()
 *   getIngrediente()   — FichaTecnicaService, EstoqueService, FichaTecnicaItemResponse.from()
 *   getFichaTecnica()  — mapeamento bidirecional (mappedBy = "fichaTecnica" em FichaTecnica)
 *
 * Relacionamentos:
 *   ManyToOne → FichaTecnica  (mappedBy = "fichaTecnica" na classe FichaTecnica)
 *   ManyToOne → Ingrediente   (mappedBy = "ingrediente" na classe Ingrediente)
 */
@Entity
@Table(
    name = "ficha_tecnica_item",
    uniqueConstraints = {
        // Um ingrediente não pode aparecer duas vezes na mesma ficha técnica
        @UniqueConstraint(
            name = "uq_fti_ficha_ingrediente",
            columnNames = {"ficha_tecnica_id", "ingrediente_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FichaTecnicaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Ficha técnica à qual este item pertence.
     * cascade = ALL garante que ao salvar/deletar a ficha, os itens seguem.
     * orphanRemoval = true na FichaTecnica garante limpeza ao trocar itens.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ficha_tecnica_id", nullable = false)
    private FichaTecnica fichaTecnica;

    /**
     * Ingrediente referenciado neste item.
     * RESTRICT: não permite deletar ingrediente em uso em fichas ativas.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingrediente_id", nullable = false)
    private Ingrediente ingrediente;

    /**
     * Quantidade bruta do ingrediente necessária para o preparo.
     * Usada no cálculo: custo_item = quantidade × fatorCorrecao × custo_unitario
     */
    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantidade;

    /**
     * Fator de Correção (FC) — representa a perda no preparo.
     * FC = peso_bruto / peso_liquido
     * Mínimo 1.0 (sem perda). Ex: 1.15 = 15% de perda no pré-preparo.
     * Validado com @DecimalMin("1.0") no FichaTecnicaItemRequest (RN-08).
     */
    @Column(name = "fator_correcao", nullable = false, precision = 5, scale = 3)
    private BigDecimal fatorCorrecao;
}
