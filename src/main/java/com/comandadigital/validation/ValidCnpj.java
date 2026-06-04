package com.comandadigital.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Valida CNPJ pelo algoritmo dos dígitos verificadores (RN-07).
 * Aceita apenas 14 dígitos numéricos (sem formatação).
 * Null e blank são aceitos — use @NotBlank em conjunto se obrigatório.
 *
 * Uso:
 *   @ValidCnpj
 *   String cnpj;
 */
@Documented
@Constraint(validatedBy = CnpjValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCnpj {
    String message() default "CNPJ inválido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
