package com.comandadigital.dto.estoque;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EstoqueEntradaRequest(

    @NotNull(message = "Ingrediente é obrigatório")
    Long ingredienteId,

    @NotNull(message = "Fornecedor é obrigatório para entradas")
    Long fornecedorId,

    @NotNull(message = "Quantidade é obrigatória")
    @DecimalMin(value = "0.001", message = "Quantidade deve ser maior que zero")
    BigDecimal quantidade,

    /**
     * Número do lote do produto recebido (RF-028).
     * Importante para rastreabilidade em caso de recall.
     */
    @Size(max = 100)
    String lote,

    /**
     * Data de validade do lote (RF-028).
     * Deve ser no futuro.
     */
    @Future(message = "Data de validade deve ser uma data futura")
    LocalDate validade,

    /**
     * Custo unitário desta compra específica.
     * Usado para atualizar o custo do ingrediente (RN-05).
     */
    @DecimalMin(value = "0.0001", message = "Custo unitário deve ser maior que zero")
    BigDecimal custoUnitario,

    @Size(max = 300)
    String observacao
) {}
