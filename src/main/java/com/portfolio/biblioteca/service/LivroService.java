package com.portfolio.biblioteca.service;

import com.portfolio.biblioteca.dto.LivroDTO;
import com.portfolio.biblioteca.exception.RecursoNaoEncontradoException;
import com.portfolio.biblioteca.exception.RegraDeNegocioException;
import com.portfolio.biblioteca.model.Livro;
import com.portfolio.biblioteca.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LivroService {

    private final LivroRepository livroRepository;

    // ─── Listar todos (com paginação) ──────────────────────────────────────────
    public Page<LivroDTO.Response> listarTodos(Pageable pageable) {
        return livroRepository.findAll(pageable)
                .map(LivroDTO.Response::fromEntity);
    }

    // ─── Buscar por ID ─────────────────────────────────────────────────────────
    public LivroDTO.Response buscarPorId(Long id) {
        Livro livro = buscarEntidadePorId(id);
        return LivroDTO.Response.fromEntity(livro);
    }

    // ─── Buscar por título ou autor ────────────────────────────────────────────
    public Page<LivroDTO.Response> buscar(String termo, Pageable pageable) {
        return livroRepository
                .findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(termo, termo, pageable)
                .map(LivroDTO.Response::fromEntity);
    }

    // ─── Filtrar por gênero ────────────────────────────────────────────────────
    public Page<LivroDTO.Response> filtrarPorGenero(Livro.Genero genero, Pageable pageable) {
        return livroRepository.findByGenero(genero, pageable)
                .map(LivroDTO.Response::fromEntity);
    }

    // ─── Listar disponíveis ────────────────────────────────────────────────────
    public Page<LivroDTO.Response> listarDisponiveis(Pageable pageable) {
        return livroRepository.findDisponiveis(pageable)
                .map(LivroDTO.Response::fromEntity);
    }

    // ─── Cadastrar ─────────────────────────────────────────────────────────────
    @Transactional
    public LivroDTO.Response cadastrar(LivroDTO.Request request) {
        if (livroRepository.existsByIsbn(request.getIsbn())) {
            throw new RegraDeNegocioException(
                    "Já existe um livro cadastrado com o ISBN: " + request.getIsbn());
        }

        Livro livro = Livro.builder()
                .titulo(request.getTitulo())
                .autor(request.getAutor())
                .isbn(request.getIsbn())
                .anoPublicacao(request.getAnoPublicacao())
                .editora(request.getEditora())
                .genero(request.getGenero() != null ? request.getGenero() : Livro.Genero.OUTROS)
                .quantidadeDisponivel(request.getQuantidadeDisponivel())
                .build();

        Livro salvo = livroRepository.save(livro);
        return LivroDTO.Response.fromEntity(salvo);
    }

    // ─── Atualizar ─────────────────────────────────────────────────────────────
    @Transactional
    public LivroDTO.Response atualizar(Long id, LivroDTO.Request request) {
        Livro livro = buscarEntidadePorId(id);

        // Verifica se o novo ISBN já pertence a outro livro
        livroRepository.findByIsbn(request.getIsbn()).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new RegraDeNegocioException(
                        "ISBN " + request.getIsbn() + " já está em uso por outro livro.");
            }
        });

        livro.setTitulo(request.getTitulo());
        livro.setAutor(request.getAutor());
        livro.setIsbn(request.getIsbn());
        livro.setAnoPublicacao(request.getAnoPublicacao());
        livro.setEditora(request.getEditora());
        livro.setGenero(request.getGenero() != null ? request.getGenero() : livro.getGenero());
        livro.setQuantidadeDisponivel(request.getQuantidadeDisponivel());

        return LivroDTO.Response.fromEntity(livroRepository.save(livro));
    }

    // ─── Excluir ───────────────────────────────────────────────────────────────
    @Transactional
    public void excluir(Long id) {
        Livro livro = buscarEntidadePorId(id);
        livroRepository.delete(livro);
    }

    // ─── Métodos internos ─────────────────────────────────────────────────────
    public Livro buscarEntidadePorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Livro com ID " + id + " não encontrado."));
    }
}
