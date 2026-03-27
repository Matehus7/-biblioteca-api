package com.portfolio.biblioteca.repository;

import com.portfolio.biblioteca.model.Emprestimo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    Page<Emprestimo> findByEmailUsuario(String emailUsuario, Pageable pageable);

    Page<Emprestimo> findByStatus(Emprestimo.Status status, Pageable pageable);

    boolean existsByLivroIdAndStatus(Long livroId, Emprestimo.Status status);

    // Busca empréstimos atrasados (data prevista < hoje e ainda ativos)
    @Query("SELECT e FROM Emprestimo e WHERE e.status = 'ATIVO' AND e.dataDevolucaoPrevista < :hoje")
    List<Emprestimo> findAtrasados(@Param("hoje") LocalDate hoje);
}
