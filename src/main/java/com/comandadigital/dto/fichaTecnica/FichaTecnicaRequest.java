package com.comandadigital.dto.fichaTecnica;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record FichaTecnicaRequest(

    @NotNull(message = "Prato é obrigatório")
    Long pratoId,

    @NotNull(message = "Rendimento é obrigatório")
    @DecimalMin(value = "0.001", message = "Rendimento deve ser maior que zero")
    BigDecimal rendimento,

    /**
     * Instruções passo a passo de preparo (RF-014).
     * Ex: "1. Tempere o frango com sal e pimenta.\n2. Grelhe por 8 minutos de cada lado."
     */
    String modoPreparo,

    @NotEmpty(message = "A ficha técnica deve ter pelo menos um ingrediente")
    @Valid
    List<FichaTecnicaItemRequest> itens
) {}
