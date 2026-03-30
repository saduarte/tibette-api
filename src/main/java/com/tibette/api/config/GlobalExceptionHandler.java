package com.tibette.api.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Captura exceções lançadas em qualquer controller e retorna
 * respostas JSON limpas — sem stack trace exposto ao cliente.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Erros de validação (@Valid) — campo inválido, campo obrigatório etc. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
        MethodArgumentNotValidException ex
    ) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        return ResponseEntity.badRequest().body(Map.of(
            "status", 400,
            "error", "Dados inválidos",
            "fields", fieldErrors,
            "timestamp", LocalDateTime.now().toString()
        ));
    }

    /** Acesso negado — usuária sem permissão tentando acessar rota protegida */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
            "status", 403,
            "error", "Acesso negado",
            "message", "Você não tem permissão para acessar este recurso.",
            "timestamp", LocalDateTime.now().toString()
        ));
    }

    /** Regras de negócio — lançadas pelos services com mensagem amigável */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of(
            "status", 400,
            "error", "Erro na requisição",
            "message", ex.getMessage(),
            "timestamp", LocalDateTime.now().toString()
        ));
    }

    /** Qualquer outra coisa inesperada */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
            "status", 500,
            "error", "Erro interno",
            "message", "Algo deu errado. Tente novamente.",
            "timestamp", LocalDateTime.now().toString()
        ));
    }
}
