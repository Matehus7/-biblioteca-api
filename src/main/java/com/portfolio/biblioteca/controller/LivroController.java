package com.portfolio.biblioteca.controller;

import com.portfolio.biblioteca.dto.LivroDTO;
import com.portfolio.biblioteca.model.Livro;
import com.portfolio.biblioteca.service.LivroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/livros")
@RequiredArgsConstructor
@Tag(name = "Livros", description = "Gerenciamento do acervo da biblioteca")
public class LivroController {

    private final LivroService livroService;

    // ─── GET /livros ───────────────────────────────────────────────────────────
    @GetMapping
    @Operation(summary = "Listar todos os livros", description = "Retorna todos os livros com paginação e ordenação")
    public ResponseEntity<Page<LivroDTO.Response>> listarTodos(
            @Parameter(description = "Termo de busca por título ou autor")
            @RequestParam(required = false) String busca,

            @Parameter(description = "Filtrar por gênero")
            @RequestParam(required = false) Livro.Genero genero,

            @Parameter(description = "Listar apenas disponíveis")
            @RequestParam(defaultValue = "false") boolean apenasDisponiveis,

            @Parameter(description = "Número da página (começa em 0)")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Tamanho da página")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Campo para ordenação")
            @RequestParam(defaultValue = "titulo") String sort
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));

        Page<LivroDTO.Response> resultado;

        if (busca != null && !busca.isBlank()) {
            resultado = livroService.buscar(busca, pageable);
        } else if (genero != null) {
            resultado = livroService.filtrarPorGenero(genero, pageable);
        } else if (apenasDisponiveis) {
            resultado = livroService.listarDisponiveis(pageable);
        } else {
            resultado = livroService.listarTodos(pageable);
        }

        return ResponseEntity.ok(resultado);
    }

    // ─── GET /livros/{id} ──────────────────────────────────────────────────────
    @GetMapping("/{id}")
    @Operation(summary = "Buscar livro por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Livro encontrado"),
            @ApiResponse(responseCode = "404", description = "Livro não encontrado")
    })
    public ResponseEntity<LivroDTO.Response> buscarPorId(
            @Parameter(description = "ID do livro") @PathVariable Long id) {
        return ResponseEntity.ok(livroService.buscarPorId(id));
    }

    // ─── POST /livros ──────────────────────────────────────────────────────────
    @PostMapping
    @Operation(summary = "Cadastrar novo livro")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Livro cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "422", description = "ISBN já cadastrado")
    })
    public ResponseEntity<LivroDTO.Response> cadastrar(
            @Valid @RequestBody LivroDTO.Request request) {
        LivroDTO.Response livro = livroService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(livro);
    }

    // ─── PUT /livros/{id} ──────────────────────────────────────────────────────
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar livro existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Livro atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Livro não encontrado"),
            @ApiResponse(responseCode = "422", description = "ISBN em uso por outro livro")
    })
    public ResponseEntity<LivroDTO.Response> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody LivroDTO.Request request) {
        return ResponseEntity.ok(livroService.atualizar(id, request));
    }

    // ─── DELETE /livros/{id} ───────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir livro")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Livro excluído"),
            @ApiResponse(responseCode = "404", description = "Livro não encontrado")
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        livroService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
