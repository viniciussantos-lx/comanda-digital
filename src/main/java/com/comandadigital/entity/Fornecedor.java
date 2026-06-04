package com.comandadigital.entity;

import com.comandadigital.enums.StatusGeral;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "fornecedor")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Fornecedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "razao_social", nullable = false, length = 200)
    private String razaoSocial;

    /**
     * CNPJ validado pelo algoritmo (RN-07).
     * Armazenado apenas com dígitos (14 chars).
     * A formatação é feita na camada de apresentação.
     */
    @Column(unique = true, length = 14)
    private String cnpj;

    @Column(length = 20)
    private String telefone;

    @Column(length = 200)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusGeral status;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    /**
     * Catálogo de ingredientes fornecidos com preços (RF-022).
     * Base da cotação comparativa (RF-023).
     */
    @OneToMany(mappedBy = "fornecedor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FornecedorProduto> produtos;

    /**
     * Histórico de pedidos de compra deste fornecedor (RF-024).
     */
    @OneToMany(mappedBy = "fornecedor", fetch = FetchType.LAZY)
    private List<PedidoCompra> pedidosCompra;
}
