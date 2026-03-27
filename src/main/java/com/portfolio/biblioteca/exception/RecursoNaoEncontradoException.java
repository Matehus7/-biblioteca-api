package com.portfolio.biblioteca.exception;

// ─── Exceções de Negócio ───────────────────────────────────────────────────────

public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
