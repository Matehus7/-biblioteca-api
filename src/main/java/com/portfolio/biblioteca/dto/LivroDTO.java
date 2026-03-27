package com.portfolio.biblioteca.dto;

import com.portfolio.biblioteca.model.Livro;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

public class LivroDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Dados para criar ou atualizar um livro")
    public static class Request {

        @NotBlank(message = "Título é obrigatório")
        @Size(min = 2, max = 200)
        @Schema(description = "Título do livro", example = "Clean Code")
        private String titulo;

        @NotBlank(message = "Autor é obrigatório")
        @Schema(description = "Nome do autor", example = "Robert C. Martin")
        private String autor;

        @NotBlank(message = "ISBN é obrigatório")
        @Pattern(regexp = "\\d{10}|\\d{13}", message = "ISBN deve ter 10 ou 13 dígitos")
        @Schema(description = "ISBN do livro", example = "9788550800653")
        private String isbn;

        @NotNull(message = "Ano de publicação é obrigatório")
        @Min(value = 1000) @Max(value = 2100)
        @Schema(description = "Ano de publicação", example = "2009")
        private Integer anoPublicacao;

        @NotBlank(message = "Editora é obrigatória")
        @Schema(description = "Nome da editora", example = "Alta Books")
        private String editora;

        @Schema(description = "Gênero do livro", example = "TECNOLOGIA")
        private Livro.Genero genero;

        @NotNull(message = "Quantidade disponível é obrigatória")
        @Min(value = 0)
        @Schema(description = "Quantidade de exemplares disponíveis", example = "5")
        private Integer quantidadeDisponivel;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Resposta com dados do livro")
    public static class Response {
        private Long id;
        private String titulo;
        private String autor;
        private String isbn;
        private Integer anoPublicacao;
        private String editora;
        private Livro.Genero genero;
        private Integer quantidadeDisponivel;
        private LocalDateTime criadoEm;
        private LocalDateTime atualizadoEm;

        public static Response fromEntity(Livro livro) {
            return Response.builder()
                    .id(livro.getId())
                    .titulo(livro.getTitulo())
                    .autor(livro.getAutor())
                    .isbn(livro.getIsbn())
                    .anoPublicacao(livro.getAnoPublicacao())
                    .editora(livro.getEditora())
                    .genero(livro.getGenero())
                    .quantidadeDisponivel(livro.getQuantidadeDisponivel())
                    .criadoEm(livro.getCriadoEm())
                    .atualizadoEm(livro.getAtualizadoEm())
                    .build();
        }
    }
}
