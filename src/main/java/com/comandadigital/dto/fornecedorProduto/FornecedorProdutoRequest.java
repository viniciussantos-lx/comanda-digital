package com.comandadigital.dto.fornecedorProduto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record FornecedorProdutoRequest(

    @NotNull(message = "Ingrediente é obrigatório")
    Long ingredienteId,

    @NotNull(message = "Preço é obrigatório")
    @DecimalMin(value = "0.0001", message = "Preço deve ser maior que zero")
    @Digits(integer = 8, fraction = 4)
    BigDecimal preco,

    @NotBlank(message = "Unidade de venda é obrigatória")
    @Size(max = 20)
    String unidadeVenda,

    @Min(value = 1, message = "Prazo de entrega deve ser no mínimo 1 dia")
    Integer prazoEntregaDias,

    Boolean preferencial
) {}
