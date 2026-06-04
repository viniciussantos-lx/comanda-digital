package com.comandadigital.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Lançada quando um e-mail já está cadastrado no sistema (RN-10).
 * Retorna HTTP 409 Conflict — semanticamente mais correto que 422,
 * pois indica conflito com recurso existente, não erro de validação.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class EmailJaCadastradoException extends RuntimeException {
    public EmailJaCadastradoException(String email) {
        super("E-mail já cadastrado: " + email);
    }
}
