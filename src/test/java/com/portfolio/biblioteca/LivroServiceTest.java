package com.portfolio.biblioteca;

import com.portfolio.biblioteca.dto.LivroDTO;
import com.portfolio.biblioteca.exception.RecursoNaoEncontradoException;
import com.portfolio.biblioteca.exception.RegraDeNegocioException;
import com.portfolio.biblioteca.model.Livro;
import com.portfolio.biblioteca.repository.LivroRepository;
import com.portfolio.biblioteca.service.LivroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes unitários - LivroService")
class LivroServiceTest {

    @Mock
    private LivroRepository livroRepository;

    @InjectMocks
    private LivroService livroService;

    private LivroDTO.Request requestValido;
    private Livro livroExistente;

    @BeforeEach
    void setUp() {
        requestValido = LivroDTO.Request.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9788550800653")
                .anoPublicacao(2009)
                .editora("Alta Books")
                .genero(Livro.Genero.TECNOLOGIA)
                .quantidadeDisponivel(5)
                .build();

        livroExistente = Livro.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9788550800653")
                .anoPublicacao(2009)
                .editora("Alta Books")
                .genero(Livro.Genero.TECNOLOGIA)
                .quantidadeDisponivel(5)
                .build();
    }

    @Test
    @DisplayName("Deve cadastrar um livro com sucesso")
    void deveCadastrarLivroComSucesso() {
        when(livroRepository.existsByIsbn(anyString())).thenReturn(false);
        when(livroRepository.save(any(Livro.class))).thenReturn(livroExistente);

        LivroDTO.Response response = livroService.cadastrar(requestValido);

        assertThat(response).isNotNull();
        assertThat(response.getTitulo()).isEqualTo("Clean Code");
        assertThat(response.getIsbn()).isEqualTo("9788550800653");
        verify(livroRepository, times(1)).save(any(Livro.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao cadastrar livro com ISBN duplicado")
    void deveLancarExcecaoIsbnDuplicado() {
        when(livroRepository.existsByIsbn(anyString())).thenReturn(true);

        assertThatThrownBy(() -> livroService.cadastrar(requestValido))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("ISBN");

        verify(livroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar RecursoNaoEncontradoException ao buscar livro inexistente")
    void deveLancarExcecaoLivroNaoEncontrado() {
        when(livroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> livroService.buscarPorId(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Deve retornar livro ao buscar por ID válido")
    void deveRetornarLivroPorIdValido() {
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livroExistente));

        LivroDTO.Response response = livroService.buscarPorId(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Deve excluir livro existente com sucesso")
    void deveExcluirLivroComSucesso() {
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livroExistente));
        doNothing().when(livroRepository).delete(any(Livro.class));

        assertThatCode(() -> livroService.excluir(1L)).doesNotThrowAnyException();
        verify(livroRepository, times(1)).delete(livroExistente);
    }
}
