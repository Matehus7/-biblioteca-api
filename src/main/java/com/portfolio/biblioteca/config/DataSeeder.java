package com.portfolio.biblioteca.config;

import com.portfolio.biblioteca.model.Livro;
import com.portfolio.biblioteca.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    @Bean
    @Profile("!test") // Não executa nos testes
    CommandLineRunner seedDatabase(LivroRepository livroRepository) {
        return args -> {
            if (livroRepository.count() > 0) {
                log.info("Banco já possui dados. Seed ignorado.");
                return;
            }

            log.info("Inserindo dados iniciais...");

            List<Livro> livros = List.of(
                Livro.builder()
                    .titulo("Clean Code")
                    .autor("Robert C. Martin")
                    .isbn("9788550800653")
                    .anoPublicacao(2009)
                    .editora("Alta Books")
                    .genero(Livro.Genero.TECNOLOGIA)
                    .quantidadeDisponivel(5)
                    .build(),
                Livro.builder()
                    .titulo("O Programador Pragmático")
                    .autor("Andrew Hunt, David Thomas")
                    .isbn("9788375220919")
                    .anoPublicacao(2019)
                    .editora("Bookman")
                    .genero(Livro.Genero.TECNOLOGIA)
                    .quantidadeDisponivel(3)
                    .build(),
                Livro.builder()
                    .titulo("Domain-Driven Design")
                    .autor("Eric Evans")
                    .isbn("9780321125217")
                    .anoPublicacao(2003)
                    .editora("Addison-Wesley")
                    .genero(Livro.Genero.TECNOLOGIA)
                    .quantidadeDisponivel(2)
                    .build(),
                Livro.builder()
                    .titulo("1984")
                    .autor("George Orwell")
                    .isbn("9788535914849")
                    .anoPublicacao(1949)
                    .editora("Companhia das Letras")
                    .genero(Livro.Genero.FICCAO)
                    .quantidadeDisponivel(8)
                    .build(),
                Livro.builder()
                    .titulo("Sapiens")
                    .autor("Yuval Noah Harari")
                    .isbn("9788535922798")
                    .anoPublicacao(2015)
                    .editora("Companhia das Letras")
                    .genero(Livro.Genero.NAO_FICCAO)
                    .quantidadeDisponivel(4)
                    .build()
            );

            livroRepository.saveAll(livros);
            log.info("{} livros inseridos com sucesso.", livros.size());
        };
    }
}
