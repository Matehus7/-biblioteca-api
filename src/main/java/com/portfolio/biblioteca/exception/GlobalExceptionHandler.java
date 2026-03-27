package com.portfolio.biblioteca.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Tratamento centralizado de exceções.
 * Garante que a API NUNCA retorne erro 500 sem explicação.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ─── 404 - Recurso não encontrado ─────────────────────────────────────────
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleRecursoNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    // ─── 422 - Regra de negócio violada ───────────────────────────────────────
    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ErrorResponse> handleRegraDeNegocio(RegraDeNegocioException ex) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ErrorResponse.of(HttpStatus.UNPROCESSABLE_ENTITY.value(), ex.getMessage()));
    }

    // ─── 400 - Validação de campos (@Valid) ────────────────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String campo = ((FieldError) error).getField();
            String mensagem = error.getDefaultMessage();
            erros.put(campo, mensagem);
        });

        ValidationErrorResponse response = ValidationErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .mensagem("Erro de validação nos campos")
                .timestamp(LocalDateTime.now())
                .erros(erros)
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    // ─── 500 - Erro genérico (fallback) ───────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleErroGenerico(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(500, "Erro interno do servidor. Contate o suporte."));
    }

    // ─── DTOs de Erro ─────────────────────────────────────────────────────────

    @Getter
    @AllArgsConstructor
    @Builder
    @Schema(description = "Resposta de erro padrão")
    public static class ErrorResponse {
        private int status;
        private String mensagem;
        private LocalDateTime timestamp;

        public static ErrorResponse of(int status, String mensagem) {
            return ErrorResponse.builder()
                    .status(status)
                    .mensagem(mensagem)
                    .timestamp(LocalDateTime.now())
                    .build();
        }
    }

    @Getter
    @AllArgsConstructor
    @Builder
    @Schema(description = "Resposta de erro de validação")
    public static class ValidationErrorResponse {
        private int status;
        private String mensagem;
        private LocalDateTime timestamp;
        private Map<String, String> erros;
    }
}
