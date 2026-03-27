package com.portfolio.biblioteca.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "emprestimos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_id", nullable = false)
    @NotNull(message = "Livro é obrigatório")
    private Livro livro;

    @NotBlank(message = "Nome do usuário é obrigatório")
    @Column(name = "nome_usuario", nullable = false)
    private String nomeUsuario;

    @NotBlank(message = "Email do usuário é obrigatório")
    @Email(message = "Email inválido")
    @Column(name = "email_usuario", nullable = false)
    private String emailUsuario;

    @Column(name = "data_emprestimo", nullable = false)
    private LocalDate dataEmprestimo;

    @Column(name = "data_devolucao_prevista", nullable = false)
    private LocalDate dataDevolucaoPrevista;

    @Column(name = "data_devolucao_real")
    private LocalDate dataDevolucaoReal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.ATIVO;

    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
        if (dataEmprestimo == null) {
            dataEmprestimo = LocalDate.now();
        }
        if (dataDevolucaoPrevista == null) {
            dataDevolucaoPrevista = dataEmprestimo.plusDays(14);
        }
    }

    public enum Status {
        ATIVO, DEVOLVIDO, ATRASADO
    }
}
