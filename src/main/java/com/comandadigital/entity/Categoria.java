package com.comandadigital.entity;

import com.comandadigital.enums.StatusGeral;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "categoria")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    @Column(length = 300)
    private String descricao;

    /**
     * Ordem de exibição no cardápio público.
     * Categorias com menor valor aparecem primeiro.
     * Ex: Entradas = 1, Pratos Principais = 2, Sobremesas = 3
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer ordem = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusGeral status;

    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<Prato> pratos;
}
