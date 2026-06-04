package com.comandadigital.dto.fornecedor;

import jakarta.validation.constraints.*;

public record FornecedorRequest(

    @NotBlank(message = "Razão social é obrigatória")
    @Size(min = 2, max = 200)
    String razaoSocial,

    /**
     * Apenas dígitos (14 chars). Validado pelo algoritmo via @ValidCnpj (RN-07).
     * A formatação é feita na apresentação.
     */
    @com.comandadigital.validation.ValidCnpj
    String cnpj,

    @Size(max = 20)
    String telefone,

    @Email(message = "E-mail inválido")
    @Size(max = 200)
    String email
) {}
