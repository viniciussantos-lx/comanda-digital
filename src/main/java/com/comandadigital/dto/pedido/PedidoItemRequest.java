package com.comandadigital.dto.pedido;

import jakarta.validation.constraints.*;

public record PedidoItemRequest(

    @NotNull(message = "Prato é obrigatório")
    Long pratoId,

    @NotNull(message = "Quantidade é obrigatória")
    @Min(value = 1, message = "Quantidade mínima é 1")
    @Max(value = 50, message = "Quantidade máxima por item é 50")
    Integer quantidade,

    /**
     * Personalização deste item (RF-003).
     * Ex: "sem cebola", "ponto bem passado", "sem glúten".
     * Exibida na tela da cozinha ao lado do item.
     */
    @Size(max = 300, message = "Observação deve ter no máximo 300 caracteres")
    String observacoes
) {}
