package com.portfolio.biblioteca.repository;

import com.portfolio.biblioteca.model.Livro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LivroRepository extends JpaRepository<Livro, Long> {

    boolean existsByIsbn(String isbn);

    Optional<Livro> findByIsbn(String isbn);

    // Busca por título OU autor (ignora case)
    Page<Livro> findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(
            String titulo, String autor, Pageable pageable);

    // Filtra por gênero
    Page<Livro> findByGenero(Livro.Genero genero, Pageable pageable);

    // Busca apenas livros com exemplares disponíveis
    @Query("SELECT l FROM Livro l WHERE l.quantidadeDisponivel > 0")
    Page<Livro> findDisponiveis(Pageable pageable);
}
