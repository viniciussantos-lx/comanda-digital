package com.comandadigital.dto.prato;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PratoRequest(

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 2, max = 150)
    String nome,

    String descricao,

    /**
     * URL da foto do prato (RF-010).
     * Pode ser URL externa (CDN, S3) ou caminho relativo.
     */
    @Size(max = 500, message = "URL da foto deve ter no máximo 500 caracteres")
    String fotoUrl,

    @NotNull(message = "Preço de venda é obrigatório")
    @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
    @Digits(integer = 8, fraction = 2)
    BigDecimal precoVenda,

    /**
     * Tempo estimado de preparo em minutos (RF-002, RF-010).
     * Exibido no cardápio público e na tela da cozinha.
     */
    @Min(value = 1, message = "Tempo de preparo deve ser maior que zero")
    @Max(value = 999, message = "Tempo de preparo não pode exceder 999 minutos")
    Integer tempoPreparoMin,

    @NotNull(message = "Categoria é obrigatória")
    Long categoriaId
) {}
