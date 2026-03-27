package com.portfolio.biblioteca.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Biblioteca API")
                        .description("""
                                API RESTful para gerenciamento de biblioteca.
                                
                                **Funcionalidades:**
                                - 📚 Cadastro e consulta de livros com filtros
                                - 📋 Gestão de empréstimos e devoluções
                                - ✅ Controle automático de disponibilidade
                                - ⏰ Identificação de empréstimos atrasados
                                
                                **Projeto de Portfólio** - Java Backend | Spring Boot 3 | PostgreSQL
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Seu Nome")
                                .email("seuemail@email.com")
                                .url("https://github.com/seuusuario"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
