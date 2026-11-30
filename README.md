```markdown
# 🛒 ProgTech Store - Backend

Backend de uma plataforma de e-commerce (marketplace) desenvolvida com **Arquitetura Hexagonal (Ports & Adapters)**, utilizando **Java 21** e **Spring Boot**.

---

## 🚀 Tecnologias Utilizadas

* **Linguagem:** Java 21 (Java puro no domínio, sem dependência de Lombok)
* **Framework:** Spring Boot 3.4+ (Web, Data JPA, Security)
* **Base de Dados:** PostgreSQL (`progtech_store`)
* **Arquitetura:** Hexagonal Architecture (Domain-Centric)
* **Build & Dependências:** Maven (`./mvnw`)
* **Testes:** JUnit 5, Mockito

---

## 📂 Estrutura do Projeto (Arquitetura Hexagonal)

```text
src/main/java/com/progtech/backend/
├── adapter/              # Adaptadores de Entrada e Saída
│   ├── config/           # Configurações de Beans (ProductConfig, UserConfig)
│   ├── input/rest/       # Controllers REST (AuthController, ProductController)
│   └── output/postgres/  # Repositórios JPA, Entidades e Adaptadores (PostgreSQL)
├── core/                 # Núcleo da Aplicação (Domínio e Regras de Negócio)
│   ├── domain/           # Entidades de Domínio (Product, User), Enums e Exceções
│   ├── port/             # Portas de Entrada (Use Cases) e Saída (Repositories)
│   └── service/          # Casos de Uso / Lógica de Negócio (AuthService, ProductService)
└── infrastructure/       # Configurações globais de infraestrutura
    └── config/           # SecurityConfig (PasswordEncoder), etc.

```

---

## ⚙️ Configuração da Base de Dados (PostgreSQL)

Certifica-te de que o serviço PostgreSQL está ativo localmente e que a base de dados `progtech_store` e as permissões do utilizador estão criadas:

```sql
CREATE DATABASE progtech_store;
\c progtech_store

GRANT ALL ON SCHEMA public TO wesley;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO wesley;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO wesley;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO wesley;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO wesley;

```

As propriedades de ligação estão configuradas em `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/progtech_store
    username: wesley
    password: sua_password
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

```

---

## 🏃 Como Executar o Projeto

1. **Clonar o repositório e entrar na pasta:**
```bash
git clone <url-do-repositorio>
cd backend

```


2. **Executar os testes unitários e de contexto:**
```bash
./mvnw clean test

```


3. **Iniciar a aplicação:**
```bash
./mvnw spring-boot:run

```



A API estará acessível em `http://localhost:8080`.

---

## 💡 Decisões Arquiteturais

* **Isolamento de Domínio:** O pacote `core` não possui dependências de frameworks externos (Spring/JPA), facilitando os testes unitários e a manutenção.
* **Precisão Monetária:** Valores financeiros são armazenados e processados em cêntimos (`long priceCents`) para evitar erros de arredondamento de ponto flutuante.

---

## 👤 Autor

Desenvolvido por **Wesley Agnaldo Semende**.

```

```