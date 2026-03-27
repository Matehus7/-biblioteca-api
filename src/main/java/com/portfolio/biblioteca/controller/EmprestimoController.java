package com.portfolio.biblioteca.controller;

import com.portfolio.biblioteca.dto.EmprestimoDTO;
import com.portfolio.biblioteca.model.Emprestimo;
import com.portfolio.biblioteca.service.EmprestimoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/emprestimos")
@RequiredArgsConstructor
@Tag(name = "Empréstimos", description = "Gerenciamento de empréstimos e devoluções")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    @GetMapping
    @Operation(summary = "Listar todos os empréstimos")
    public ResponseEntity<Page<EmprestimoDTO.Response>> listarTodos(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Emprestimo.Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("criadoEm").descending());

        Page<EmprestimoDTO.Response> resultado;
        if (email != null) {
            resultado = emprestimoService.listarPorUsuario(email, pageable);
        } else if (status != null) {
            resultado = emprestimoService.listarPorStatus(status, pageable);
        } else {
            resultado = emprestimoService.listarTodos(pageable);
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar empréstimo por ID")
    public ResponseEntity<EmprestimoDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(emprestimoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar novo empréstimo")
    public ResponseEntity<EmprestimoDTO.Response> criar(
            @Valid @RequestBody EmprestimoDTO.Request request) {
        EmprestimoDTO.Response emprestimo = emprestimoService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(emprestimo);
    }

    @PatchMapping("/{id}/devolver")
    @Operation(summary = "Registrar devolução de livro")
    public ResponseEntity<EmprestimoDTO.Response> devolver(@PathVariable Long id) {
        return ResponseEntity.ok(emprestimoService.registrarDevolucao(id));
    }
}
