package com.comandadigital.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Bean Validation: @Valid falhou */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String campo = ((FieldError) error).getField();
            erros.put(campo, error.getDefaultMessage());
        });
        return ResponseEntity.badRequest().body(Map.of(
            "timestamp", LocalDateTime.now(),
            "status",    400,
            "erro",      "Dados inválidos",
            "campos",    erros
        ));
    }

    /** E-mail duplicado → 409 Conflict (RN-10) */
    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<Map<String, Object>> handleEmailDuplicado(
            EmailJaCadastradoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(erroBody(409, ex.getMessage()));
    }

    /** Regra de negócio violada → 422 */
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<Map<String, Object>> handleRegra(RegraNegocioException ex) {
        return ResponseEntity.unprocessableEntity()
            .body(erroBody(422, ex.getMessage()));
    }

    /** Recurso não encontrado → 404 */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            RecursoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(erroBody(404, ex.getMessage()));
    }

    /** Credenciais inválidas no login → 401 */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(
            BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(erroBody(401, "E-mail ou senha inválidos"));
    }

    /** Acesso negado pelo @PreAuthorize → 403 */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(
            AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(erroBody(403, "Acesso negado: você não tem permissão para esta operação"));
    }

    /** Qualquer outra exceção → 500 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        return ResponseEntity.internalServerError()
            .body(erroBody(500, "Erro interno. Contate o suporte."));
    }

    private Map<String, Object> erroBody(int status, String mensagem) {
        return Map.of(
            "timestamp", LocalDateTime.now(),
            "status",    status,
            "erro",      mensagem
        );
    }
}
