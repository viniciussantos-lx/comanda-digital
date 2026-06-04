package com.comandadigital.dto.fichaTecnica;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record FichaTecnicaItemRequest(
    @NotNull Long ingredienteId,
    @NotNull @DecimalMin("0.001") BigDecimal quantidade,
    @NotNull @DecimalMin("1.0") BigDecimal fatorCorrecao
) {}
