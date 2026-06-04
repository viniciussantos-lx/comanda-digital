package com.comandadigital.dto.ingrediente;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record IngredienteRequest(

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 2, max = 150)
    String nome,

    /**
     * SKU (Stock Keeping Unit) — código único do ingrediente.
     * Opcional no cadastro, mas único quando informado.
     */
    @Size(max = 50, message = "SKU deve ter no máximo 50 caracteres")
    String sku,

    @NotBlank(message = "Unidade de medida é obrigatória")
    @Size(max = 10, message = "Unidade: KG, G, L, ML, UN, etc.")
    String unidadeMedida,

    @NotNull(message = "Custo unitário é obrigatório")
    @DecimalMin(value = "0.0001", message = "Custo deve ser maior que zero")
    @Digits(integer = 8, fraction = 4)
    BigDecimal custoUnitario,

    /**
     * Quantidade mínima em estoque para disparar alerta (RF-032).
     * Quando saldo <= estoqueMinimo, aparece em GET /api/admin/estoque/alertas.
     */
    @DecimalMin(value = "0", message = "Estoque mínimo não pode ser negativo")
    @Digits(integer = 8, fraction = 3)
    BigDecimal estoqueMinimo
) {}
