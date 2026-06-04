package com.comandadigital.dto.categoria;
import jakarta.validation.constraints.*;
public record CategoriaRequest(
    @NotBlank @Size(min=2,max=100) String nome,
    @Size(max=300) String descricao,
    Integer ordem
) {}
