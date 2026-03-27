package com.portfolio.biblioteca;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.biblioteca.dto.LivroDTO;
import com.portfolio.biblioteca.model.Livro;
import com.portfolio.biblioteca.repository.LivroRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Testes de integração - LivroController")
class LivroControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LivroRepository livroRepository;

    @AfterEach
    void limpar() {
        livroRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /api/v1/livros - deve retornar 201 com livro criado")
    void deveCriarLivro() throws Exception {
        LivroDTO.Request request = LivroDTO.Request.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9788550800653")
                .anoPublicacao(2009)
                .editora("Alta Books")
                .genero(Livro.Genero.TECNOLOGIA)
                .quantidadeDisponivel(5)
                .build();

        mockMvc.perform(post("/api/v1/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo", is("Clean Code")))
                .andExpect(jsonPath("$.isbn", is("9788550800653")))
                .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    @DisplayName("POST /api/v1/livros - deve retornar 400 com campos inválidos")
    void deveRetornar400ComCamposInvalidos() throws Exception {
        LivroDTO.Request requestInvalido = new LivroDTO.Request(); // sem campos

        mockMvc.perform(post("/api/v1/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros", notNullValue()));
    }

    @Test
    @DisplayName("GET /api/v1/livros/{id} - deve retornar 404 para ID inexistente")
    void deveRetornar404ParaIdInexistente() throws Exception {
        mockMvc.perform(get("/api/v1/livros/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem", containsString("9999")));
    }

    @Test
    @DisplayName("DELETE /api/v1/livros/{id} - deve retornar 204 ao excluir")
    void deveExcluirLivroComSucesso() throws Exception {
        Livro livro = livroRepository.save(Livro.builder()
                .titulo("Livro Teste")
                .autor("Autor Teste")
                .isbn("1234567890123")
                .anoPublicacao(2020)
                .editora("Editora Teste")
                .genero(Livro.Genero.OUTROS)
                .quantidadeDisponivel(1)
                .build());

        mockMvc.perform(delete("/api/v1/livros/" + livro.getId()))
                .andExpect(status().isNoContent());
    }
}
