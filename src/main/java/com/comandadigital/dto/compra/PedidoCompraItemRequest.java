package com.comandadigital.dto.compra;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PedidoCompraItemRequest(

    @NotNull(message = "Ingrediente é obrigatório")
    Long ingredienteId,

    @NotNull(message = "Quantidade é obrigatória")
    @DecimalMin(value = "0.001", message = "Quantidade deve ser maior que zero")
    BigDecimal quantidade,

    @NotNull(message = "Preço unitário é obrigatório")
    @DecimalMin(value = "0.0001", message = "Preço deve ser maior que zero")
    @Digits(integer = 8, fraction = 4)
    BigDecimal precoUnitario,

    @Size(max = 300)
    String observacoes
) {}
