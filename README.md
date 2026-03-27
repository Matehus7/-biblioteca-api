# 📚 Biblioteca API

API RESTful para gerenciamento de biblioteca desenvolvida como projeto de portfólio Java Backend.

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-brightgreen?style=flat-square&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=flat-square&logo=postgresql)
![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)

## 🚀 Sobre o Projeto

Sistema completo de gerenciamento de biblioteca com controle de acervo e empréstimos. Projeto desenvolvido para demonstrar domínio de **Spring Boot**, **JPA**, **tratamento de exceções** e **boas práticas REST**.

## ✅ Funcionalidades

- **Livros**: Cadastro, listagem com paginação, busca por título/autor, filtro por gênero
- **Empréstimos**: Registro de empréstimos, devolução, controle de disponibilidade
- **Validações**: Tratamento completo de erros com mensagens claras
- **Documentação**: Swagger UI disponível em `/swagger-ui.html`

## 🛠️ Tecnologias

| Tecnologia | Uso |
|---|---|
| Java 17 | Linguagem principal |
| Spring Boot 3.2 | Framework web |
| Spring Data JPA | Persistência de dados |
| PostgreSQL | Banco de dados produção |
| H2 | Banco de dados para testes |
| Springdoc OpenAPI 2 | Documentação Swagger |
| Lombok | Redução de boilerplate |
| JUnit 5 + Mockito | Testes unitários e integração |

## 📁 Estrutura do Projeto

```
src/main/java/com/portfolio/biblioteca/
├── controller/          # Endpoints REST
│   ├── LivroController.java
│   └── EmprestimoController.java
├── service/             # Regras de negócio
│   ├── LivroService.java
│   └── EmprestimoService.java
├── repository/          # Acesso ao banco de dados
│   ├── LivroRepository.java
│   └── EmprestimoRepository.java
├── model/               # Entidades JPA
│   ├── Livro.java
│   └── Emprestimo.java
├── dto/                 # Objetos de transferência de dados
│   ├── LivroDTO.java
│   └── EmprestimoDTO.java
├── exception/           # Tratamento de erros
│   ├── GlobalExceptionHandler.java
│   ├── RecursoNaoEncontradoException.java
│   └── RegraDeNegocioException.java
└── config/              # Configurações
    ├── OpenApiConfig.java
    └── DataSeeder.java
```

## ▶️ Como Executar

### Pré-requisitos

- Java 17+
- Maven 3.8+
- PostgreSQL 14+ (ou use H2 para testes)

### 1. Clone o repositório

```bash
git clone https://github.com/seuusuario/biblioteca-api.git
cd biblioteca-api
```

### 2. Configure o banco de dados

Crie o banco no PostgreSQL:

```sql
CREATE DATABASE biblioteca_db;
```

Atualize `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/biblioteca_db
spring.datasource.username=postgres
spring.datasource.password=sua_senha
```

### 3. Execute a aplicação

```bash
./mvnw spring-boot:run
```

A API estará disponível em: `http://localhost:8080`

### 4. Acesse o Swagger UI

```
http://localhost:8080/swagger-ui.html
```

## 🧪 Executar Testes

```bash
# Todos os testes (usa H2 em memória, sem precisar de PostgreSQL)
./mvnw test

# Apenas testes unitários
./mvnw test -Dtest=LivroServiceTest

# Com relatório de cobertura
./mvnw test jacoco:report
```

## 📡 Endpoints da API

### Livros

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/v1/livros` | Lista todos (com paginação e filtros) |
| `GET` | `/api/v1/livros/{id}` | Busca por ID |
| `POST` | `/api/v1/livros` | Cadastra novo livro |
| `PUT` | `/api/v1/livros/{id}` | Atualiza livro existente |
| `DELETE` | `/api/v1/livros/{id}` | Exclui livro |

**Parâmetros de query para GET /livros:**
- `busca` — pesquisa por título ou autor
- `genero` — filtra por gênero (FICCAO, TECNOLOGIA, etc.)
- `apenasDisponiveis` — lista somente com exemplares disponíveis
- `page`, `size`, `sort` — paginação e ordenação

### Empréstimos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/v1/emprestimos` | Lista todos |
| `GET` | `/api/v1/emprestimos/{id}` | Busca por ID |
| `POST` | `/api/v1/emprestimos` | Registra empréstimo |
| `PATCH` | `/api/v1/emprestimos/{id}/devolver` | Registra devolução |

## 📋 Exemplos de Uso

### Cadastrar livro

```bash
curl -X POST http://localhost:8080/api/v1/livros \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Clean Code",
    "autor": "Robert C. Martin",
    "isbn": "9788550800653",
    "anoPublicacao": 2009,
    "editora": "Alta Books",
    "genero": "TECNOLOGIA",
    "quantidadeDisponivel": 5
  }'
```

### Registrar empréstimo

```bash
curl -X POST http://localhost:8080/api/v1/emprestimos \
  -H "Content-Type: application/json" \
  -d '{
    "livroId": 1,
    "nomeUsuario": "João Silva",
    "emailUsuario": "joao@email.com"
  }'
```

### Registrar devolução

```bash
curl -X PATCH http://localhost:8080/api/v1/emprestimos/1/devolver
```

## 🏗️ Decisões Técnicas

**Por que usar DTOs separados de Entities?**
Evita expor detalhes internos do banco de dados na API e permite evoluir o modelo sem quebrar contratos com os clientes.

**Por que `@RestControllerAdvice`?**
Centraliza todo o tratamento de erros em um único lugar, garantindo respostas padronizadas e nunca deixando a API retornar um erro 500 sem explicação.

**Por que paginação em todos os GETs?**
Evita problemas de performance quando o acervo crescer. É uma boa prática que o recrutador nota.

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

---

Desenvolvido com ☕ por [Seu Nome](https://github.com/seuusuario)
