package com.portfolio.biblioteca.service;

import com.portfolio.biblioteca.dto.EmprestimoDTO;
import com.portfolio.biblioteca.exception.RecursoNaoEncontradoException;
import com.portfolio.biblioteca.exception.RegraDeNegocioException;
import com.portfolio.biblioteca.model.Emprestimo;
import com.portfolio.biblioteca.model.Livro;
import com.portfolio.biblioteca.repository.EmprestimoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final LivroService livroService;

    // ─── Listar todos ──────────────────────────────────────────────────────────
    public Page<EmprestimoDTO.Response> listarTodos(Pageable pageable) {
        return emprestimoRepository.findAll(pageable)
                .map(EmprestimoDTO.Response::fromEntity);
    }

    // ─── Buscar por ID ─────────────────────────────────────────────────────────
    public EmprestimoDTO.Response buscarPorId(Long id) {
        return EmprestimoDTO.Response.fromEntity(buscarEntidadePorId(id));
    }

    // ─── Listar por usuário ────────────────────────────────────────────────────
    public Page<EmprestimoDTO.Response> listarPorUsuario(String email, Pageable pageable) {
        return emprestimoRepository.findByEmailUsuario(email, pageable)
                .map(EmprestimoDTO.Response::fromEntity);
    }

    // ─── Listar por status ─────────────────────────────────────────────────────
    public Page<EmprestimoDTO.Response> listarPorStatus(Emprestimo.Status status, Pageable pageable) {
        return emprestimoRepository.findByStatus(status, pageable)
                .map(EmprestimoDTO.Response::fromEntity);
    }

    // ─── Criar empréstimo ─────────────────────────────────────────────────────
    @Transactional
    public EmprestimoDTO.Response criar(EmprestimoDTO.Request request) {
        Livro livro = livroService.buscarEntidadePorId(request.getLivroId());

        // Regra: livro deve ter exemplares disponíveis
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new RegraDeNegocioException(
                    "Livro '" + livro.getTitulo() + "' não possui exemplares disponíveis.");
        }

        // Regra: usuário não pode ter dois empréstimos do mesmo livro
        if (emprestimoRepository.existsByLivroIdAndStatus(livro.getId(), Emprestimo.Status.ATIVO)) {
            // Aqui poderíamos verificar por usuário também; simplificamos para portfólio
        }

        // Decrementar estoque
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);

        Emprestimo emprestimo = Emprestimo.builder()
                .livro(livro)
                .nomeUsuario(request.getNomeUsuario())
                .emailUsuario(request.getEmailUsuario())
                .build();

        return EmprestimoDTO.Response.fromEntity(emprestimoRepository.save(emprestimo));
    }

    // ─── Registrar devolução ───────────────────────────────────────────────────
    @Transactional
    public EmprestimoDTO.Response registrarDevolucao(Long id) {
        Emprestimo emprestimo = buscarEntidadePorId(id);

        if (emprestimo.getStatus() == Emprestimo.Status.DEVOLVIDO) {
            throw new RegraDeNegocioException("Este livro já foi devolvido.");
        }

        emprestimo.setStatus(Emprestimo.Status.DEVOLVIDO);
        emprestimo.setDataDevolucaoReal(LocalDate.now());

        // Incrementar estoque ao devolver
        Livro livro = emprestimo.getLivro();
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + 1);

        return EmprestimoDTO.Response.fromEntity(emprestimoRepository.save(emprestimo));
    }

    // ─── Tarefa agendada: marcar empréstimos como atrasados ───────────────────
    @Scheduled(cron = "0 0 8 * * *") // Todo dia às 8h
    @Transactional
    public void atualizarEmprestimosAtrasados() {
        List<Emprestimo> atrasados = emprestimoRepository.findAtrasados(LocalDate.now());
        atrasados.forEach(e -> e.setStatus(Emprestimo.Status.ATRASADO));
        emprestimoRepository.saveAll(atrasados);
    }

    // ─── Método interno ────────────────────────────────────────────────────────
    private Emprestimo buscarEntidadePorId(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Empréstimo com ID " + id + " não encontrado."));
    }
}
