
# 🛒 ProgTech Store - Backend (Enterprise E-Commerce API)

Backend robusto e escalável de uma plataforma de e-commerce (marketplace) desenvolvido em **Java 21** e **Spring Boot**, estruturado sob os princípios estritos da **Arquitetura Hexagonal (Ports & Adapters)**, garantindo total isolamento das regras de negócio, alta testabilidade e flexibilidade de integrações.

---

## 📑 Índice
1. [Visão Geral](#-visão-geral)
2. [Arquitetura Hexagonal (Ports & Adapters)](#-arquitetura-hexagonal-ports--adapters)
3. [Tecnologias Utilizadas](#-tecnologias-utilizadas)
4. [Módulos & Funcionalidades Principais](#-módulos--funcionalidades-principais)
   - [Sistema de Geolocalização e Haversine](#sistema-de-geolocalização-e-haversine)
   - [Cálculo Dinâmico de Taxas de Entrega](#cálculo-dinâmico-de-taxas-de-entrega)
   - [Segurança & Controlo de Acessos (JWT & RBAC)](#segurança--controlo-de-acessos-jwt--rbac)
   - [Precisão Monetária](#precisão-monetária)
5. [Documentação de Endpoints (API Reference)](#-documentação-de-endpoints-api-reference)
6. [Configuração da Base de Dados (PostgreSQL)](#-configuração-da-base-dados-postgresql)
7. [Como Executar o Projeto](#-como-executar-o-projeto)
8. [Testes & Cobertura](#-testes--cobertura)
9. [Decisões Arquiteturais](#-decisões-arquiteturais)
10. [Autor](#-autor)

---

## 🌐 Visão Geral

A **ProgTech Store** foi concebida para atender ao mercado de e-commerce e entregas geolocalizadas, oferecendo suporte para catálogos de produtos, gestão de carrinhos, processamento de pedidos (checkout), autenticação segura e um painel dedicado para a gestão e despacho de entregas em tempo real.

---

## 🏛️ Arquitetura Hexagonal (Ports & Adapters)

O projeto segue rigorosamente o padrão de Arquitetura Hexagonal para desacoplar o núcleo da aplicação de frameworks externos, bases de dados ou protocolos de transporte:

```text
src/main/java/com/progtech/backend/
├── adapter/                      # Camada de Infraestrutura e Adaptadores (External World)
│   ├── config/                   # Configurações de Beans do Spring (Security, JPA, etc.)
│   ├── input/rest/               # Adaptadores Primários (Controllers REST, DTOs)
│   └── output/postgres/          # Adaptadores Secundários (Repositórios JPA, Entidades de Persistência)
├── core/                         # Núcleo da Aplicação (Domain-Centric / Business Logic)
│   ├── domain/                   # Entidades de Domínio puro (Product, User, Delivery, Order), Enums e Exceções
│   ├── port/                     # Portas de Entrada (Use Cases) e Portas de Saída (Repositórios e Strategies)
│   └── service/                  # Implementações dos Casos de Uso e Lógica de Domínio (Services, Haversine Strategy)
└── infrastructure/               # Configurações transversais globais (Filtros JWT, Tratamento de Erros)

```

* **Independência de Framework:** O pacote `core` não possui nenhuma dependência direta de anotações do Spring Data ou frameworks web, permitindo que as regras de negócio sejam testadas de forma puramente unitária e isolada.

---

## 🚀 Tecnologias Utilizadas

* **Linguagem:** Java 21 (Utilização de recursos modernos como Records, Pattern Matching e Streams)
* **Framework:** Spring Boot 3.4+ (Spring Web, Spring Data JPA, Spring Security)
* **Base de Dados:** PostgreSQL (`progtech_store`)
* **Geolocalização:** Fórmula matemática de Haversine implementada em Java puro para cálculo ortodrómico de distâncias.
* **Autenticação:** JSON Web Token (JWT) com Spring Security e Role-Based Access Control (RBAC).
* **Build & Dependências:** Maven (`./mvnw`)
* **Testes:** JUnit 5, Mockito, Spring Security Test, MockMvc (Testes unitários e de integração).

---

## ⚙️ Módulos & Funcionalidades Principais

### 📍 Sistema de Geolocalização e Haversine

O sistema calcula a distância exata em linha reta entre o ponto de recolha (`pickupLatitude`, `pickupLongitude`) e o destino do cliente (`deliveryLatitude`, `deliveryLongitude`) utilizando a **Fórmula de Haversine**, considerando o raio médio da Terra ($R = 6371 \text{ km}$).

### 💰 Cálculo Dinâmico de Taxas de Entrega

As taxas de envio são calculadas automaticamente e retornadas em **Meticais (MZN)** com precisão absoluta:

* **Taxa Base:** Aplicada por defeito ou como valor mínimo de segurança (ex: `100.00 MZN`).
* **Preço por Quilómetro:** Multiplicador dinâmico baseado na distância calculada via Haversine.

### 🔒 Segurança & Controlo de Acessos (JWT & RBAC)

Os endpoints estão protegidos por papéis rigorosos:

* **`CUSTOMER`**: Acesso ao catálogo, criação de pedidos e estimativa de taxas de entrega.
* **`SELLER` / `ADMIN**`: Gestão de produtos, ordens e supervisão de entregas.
* **`DELIVERY`**: Acesso exclusivo ao painel de rotas e alteração de estados de entrega.

### 💳 Precisão Monetária

Todos os valores financeiros (preços de produtos, subtotais e taxas de entrega) são processados e armazenados em **cêntimos (inteiros de 64 bits - `long`)**, eliminando completamente os conhecidos problemas de arredondamento de ponto flutuante (`float`/`double`) em sistemas financeiros.

---

## 📄 Documentação de Endpoints (API Reference)

### 1. Entregas e Geolocalização

* **Calcular Taxa e Distância de Entrega (Estimativa pré-checkout)**
* `POST /api/delivery/fee-estimate`
* *Headers:* `Authorization: Bearer <JWT>`
* *Payload (Exemplo):*
```json
{
  "pickupLatitude": -25.9692,
  "pickupLongitude": 32.5732,
  "deliveryLatitude": -25.9553,
  "deliveryLongitude": -25.5892,
  "deliveryAddress": "Av. Julius Nyerere, Maputo"
}

```


* *Resposta (200 OK):*
```json
{
  "feeCents": 12500,
  "currency": "MZN",
  "distanceKm": 1.78
}

```




* **Listar Entregas Geolocalizadas (Painel de Entregas)**
* `GET /api/delivery`
* *Roles permitidas:* `DELIVERY`, `ADMIN`, `SELLER`
* *Resposta (200 OK):* Array com as entregas pendentes, em rota e concluídas contendo coordenadas e taxas.


* **Atualizar Estado da Entrega**
* `PATCH /api/delivery/{id}/status`
* *Roles permitidas:* `DELIVERY`, `ADMIN`
* *Payload:* `{"newStatus": "IN_TRANSIT"}`



---

## 🗄️ Configuração da Base de Dados (PostgreSQL)

Certifica-te de que o servidor PostgreSQL está a correr localmente e executa o seguinte script SQL para criar a base de dados e conceder permissões ao utilizador:

```sql
CREATE DATABASE progtech_store;
\c progtech_store

GRANT ALL ON SCHEMA public TO wesley;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO wesley;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO wesley;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO wesley;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO wesley;

```

As propriedades de conexão encontram-se em `src/main/resources/application.yaml`:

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

1. **Clonar o repositório e aceder ao diretório:**
```bash
git clone <url-do-repositorio>
cd backend

```


2. **Executar a suíte de testes unitários e de integração:**
```bash
./mvnw clean test

```


3. **Executar a aplicação em modo de desenvolvimento:**
```bash
./mvnw spring-boot:run

```



A API ficará disponível em `http://localhost:8080`.

---

## 🧪 Testes & Cobertura

O projeto conta com testes automatizados abrangentes:

* **Testes Unitários:** Validação isolada de regras de negócio, cálculo de Haversine e estratégias de entrega (`GeoDistanceDeliveryStrategyTest`, `DeliveryFeeServiceTest`).
* **Testes de Integração:** Validação de fluxos HTTP com `MockMvc`, persistência JPA e restrições de segurança do Spring Security (`DeliveryFeeControllerIntegrationTest`, `SecurityIntegrationTest`).

Para executar apenas os testes:

```bash
./mvnw test

```

---

## 💡 Decisões Arquiteturais e Padrões de Design

* **Design Pattern Strategy:** Implementado através da interface `DeliveryStrategy` e da classe concreta `GeoDistanceDeliveryStrategy`, permitindo que diferentes métodos de cálculo de taxas de entrega sejam injetados ou substituídos sem modificar a lógica de negócio dos casos de uso.
* **Imutabilidade e Records:** Utilização extensiva de Java `record` nos DTOs, command objects e resultados, garantindo thread-safety e código mais limpo.
* **Tratamento Global de Exceções:** Mapeamento centralizado de erros de domínio para respostas HTTP padronizadas.

---

## 👤 Autor

Desenvolvido por **Wesley Agnaldo Semende**.

```

