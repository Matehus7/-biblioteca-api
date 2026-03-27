package com.portfolio.biblioteca.dto;

import com.portfolio.biblioteca.model.Emprestimo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class EmprestimoDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Dados para criar um empréstimo")
    public static class Request {

        @NotNull(message = "ID do livro é obrigatório")
        @Schema(description = "ID do livro a ser emprestado", example = "1")
        private Long livroId;

        @NotBlank(message = "Nome do usuário é obrigatório")
        @Schema(description = "Nome completo do usuário", example = "João Silva")
        private String nomeUsuario;

        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        @Schema(description = "Email do usuário", example = "joao@email.com")
        private String emailUsuario;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Resposta com dados do empréstimo")
    public static class Response {
        private Long id;
        private Long livroId;
        private String livroTitulo;
        private String nomeUsuario;
        private String emailUsuario;
        private LocalDate dataEmprestimo;
        private LocalDate dataDevolucaoPrevista;
        private LocalDate dataDevolucaoReal;
        private Emprestimo.Status status;
        private LocalDateTime criadoEm;

        public static Response fromEntity(Emprestimo emprestimo) {
            return Response.builder()
                    .id(emprestimo.getId())
                    .livroId(emprestimo.getLivro().getId())
                    .livroTitulo(emprestimo.getLivro().getTitulo())
                    .nomeUsuario(emprestimo.getNomeUsuario())
                    .emailUsuario(emprestimo.getEmailUsuario())
                    .dataEmprestimo(emprestimo.getDataEmprestimo())
                    .dataDevolucaoPrevista(emprestimo.getDataDevolucaoPrevista())
                    .dataDevolucaoReal(emprestimo.getDataDevolucaoReal())
                    .status(emprestimo.getStatus())
                    .criadoEm(emprestimo.getCriadoEm())
                    .build();
        }
    }
}
