package com.comandadigital.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementação do algoritmo de validação de CNPJ (RN-07).
 *
 * Algoritmo:
 * 1. Remove caracteres não numéricos
 * 2. Verifica se tem 14 dígitos
 * 3. Rejeita sequências de dígitos iguais (ex: 00000000000000)
 * 4. Calcula e valida os dois dígitos verificadores
 */
public class CnpjValidator implements ConstraintValidator<ValidCnpj, String> {

    @Override
    public boolean isValid(String cnpj, ConstraintValidatorContext context) {
        // Null e blank são válidos aqui — use @NotBlank para obrigatoriedade
        if (cnpj == null || cnpj.isBlank()) return true;

        // Remove máscara se houver (aceita tanto "12345678000195" quanto "12.345.678/0001-95")
        String digits = cnpj.replaceAll("[^0-9]", "");

        // Deve ter exatamente 14 dígitos
        if (digits.length() != 14) return false;

        // Rejeita sequências de dígitos iguais (CNPJs inválidos conhecidos)
        if (digits.chars().distinct().count() == 1) return false;

        // Calcula primeiro dígito verificador
        int primeiro = calcularDigito(digits, 12);

        // Calcula segundo dígito verificador
        int segundo = calcularDigito(digits, 13);

        // Valida os dois dígitos verificadores
        return digits.charAt(12) - '0' == primeiro
            && digits.charAt(13) - '0' == segundo;
    }

    /**
     * Calcula um dígito verificador do CNPJ.
     *
     * @param digits string com 14 dígitos do CNPJ
     * @param length posição do dígito a calcular (12 = 1º verificador, 13 = 2º)
     * @return dígito verificador calculado (0-9)
     */
    private int calcularDigito(String digits, int length) {
        int soma  = 0;
        int peso  = length - 7;

        for (int i = length - 1; i >= 0; i--) {
            soma += (digits.charAt(i) - '0') * peso--;
            if (peso < 2) peso = 9;
        }

        int resto = soma % 11;
        return (resto < 2) ? 0 : (11 - resto);
    }
}
