# 🛒 ProgTech Store — Backend (Enterprise E-Commerce API)

Backend robusto e escalável de uma plataforma de e-commerce (marketplace) desenvolvido em **Java 21** e **Spring Boot 3.4+**, estruturado sob os princípios da **Arquitetura Hexagonal (Ports & Adapters)**. O núcleo de negócio é totalmente isolado de frameworks, bases de dados e protocolos de transporte, garantindo alta testabilidade e flexibilidade de integrações.

---

## 📑 Índice

1. [Visão Geral](#-visão-geral)
2. [Arquitetura Hexagonal (Ports & Adapters)](#-arquitetura-hexagonal-ports--adapters)
3. [Tecnologias Utilizadas](#-tecnologias-utilizadas)
4. [Módulos & Funcionalidades](#-módulos--funcionalidades)
   - [Geolocalização e Fórmula de Haversine](#-geolocalização-e-fórmula-de-haversine)
   - [Cálculo Dinâmico de Taxas de Entrega](#-cálculo-dinâmico-de-taxas-de-entrega)
   - [Segurança & Controlo de Acessos (JWT & RBAC)](#-segurança--controlo-de-acessos-jwt--rbac)
   - [Precisão Monetária](#-precisão-monetária)
   - [Checkout e Pagamentos](#-checkout-e-pagamentos)
5. [Documentação de Endpoints (API Reference)](#-documentação-de-endpoints-api-reference)
6. [Configuração da Base de Dados (PostgreSQL)](#-configuração-da-base-de-dados-postgresql)
7. [Como Executar o Projeto](#-como-executar-o-projeto)
8. [Testes & Cobertura](#-testes--cobertura)
9. [Decisões Arquiteturais](#-decisões-arquiteturais)
10. [Autor](#-autor)

---

## 🌐 Visão Geral

A **ProgTech Store** foi concebida para atender ao mercado de e-commerce e entregas geolocalizadas. Oferece suporte para:

- Catálogo de produtos com filtros por nome, categoria e faixa de preço;
- Gestão de stock e inventário;
- Checkout com cálculo de frete em tempo real;
- Processamento de pagamentos (M-Pesa, e-Mola) via gateways plugáveis;
- Avaliações de produtos (reviews);
- Painel do vendedor (dashboard);
- Gestão e despacho de entregas com geolocalização.

---

## 🏛️ Arquitetura Hexagonal (Ports & Adapters)

O projeto segue rigorosamente o padrão de Arquitetura Hexagonal para desacoplar o núcleo da aplicação de frameworks externos, bases de dados ou protocolos de transporte:

```text
src/main/java/com/progtech/backend/
├── adapter/                          # Camada de Infraestrutura e Adaptadores (External World)
│   ├── config/                       # Configuração de Beans do Spring (Security, JPA, Services)
│   ├── input/rest/                   # Adaptadores Primários (Controllers REST, DTOs)
│   └── output/
│       ├── delivery/                 # Adaptadores de estratégias de entrega (Yango, etc.)
│       ├── gateway/                  # Adaptadores de pagamento (M-Pesa, e-Mola)
│       ├── persistence/              # Adaptadores de persistência (JPA)
│       │   ├── entity/               # Entidades JPA
│       │   └── postgres/             # Repositórios Postgres
│       └── storage/                  # Adaptador de armazenamento local de imagens
├── core/                             # Núcleo da Aplicação (Domain-Centric / Business Logic)
│   ├── domain/                       # Entidades de Domínio puro (Order, Product, Payment, Delivery, Review, User)
│   ├── port/
│   │   ├── input/                    # Portas de Entrada (Use Cases)
│   │   └── output/                   # Portas de Saída (Repositórios, Gateways, Strategies)
│   └── service/                      # Implementações dos Casos de Uso e Lógica de Domínio
└── infrastructure/                   # Configurações transversais (Filtros JWT, Security)

Princípios aplicados:

    Independência de Framework: O pacote core não possui dependências diretas de anotações Spring Data ou frameworks web.

    Inversão de Dependência: Serviços dependem de portas (*RepositoryPort, *GatewayPort, DeliveryStrategy), não de implementações concretas.

    Strategy Pattern: DeliveryStrategy é implementada por múltiplas estratégias (StoreInternalDeliveryStrategy, PlatformInternalDeliveryStrategy, YangoDeliveryStrategy, GeoDistanceDeliveryStrategy), selecionadas via DeliveryStrategyResolver.

    Configuração explícita: Beans de serviço são instanciados via *Config.java no pacote adapter/config, mantendo o core livre de @Service.

🚀 Tecnologias Utilizadas
Categoria	Tecnologia
Linguagem	Java 21 (Records, Pattern Matching, Streams)
Framework	Spring Boot 3.4+ (Web, Data JPA, Security)
Base de Dados	PostgreSQL
Geolocalização	Fórmula de Haversine em Java puro
Autenticação	JWT + Spring Security (RBAC)
Build	Maven (./mvnw)
Testes	JUnit 5, Mockito, Spring Security Test, MockMvc

    ⚠️ Nota sobre Java 26: o projeto é compilado com Java 21 (LTS). Em ambientes com Java 26+, o Mockito (via ByteBuddy) pode não conseguir criar mocks inline. Por isso, o projeto usa a interface DeliveryStrategyResolver para permitir mocks sem inline. Recomenda-se executar com Java 21 (LTS).

⚙️ Módulos & Funcionalidades
📍 Geolocalização e Fórmula de Haversine

O sistema calcula a distância exata em linha reta entre o ponto de recolha (pickupLatitude, pickupLongitude) e o destino do cliente (deliveryLatitude, deliveryLongitude) utilizando a Fórmula de Haversine, considerando o raio médio da Terra (R=6371 kmR=6371 km).
💰 Cálculo Dinâmico de Taxas de Entrega

As taxas de envio são calculadas automaticamente e retornadas em Meticais (MZN) com precisão absoluta:

    Taxa Base: Valor mínimo de segurança (ex: 100.00 MZN).

    Preço por Quilómetro: Multiplicador dinâmico baseado na distância calculada via Haversine.

As estratégias de entrega são plugáveis via DeliveryStrategy:

    StoreInternalDeliveryStrategy — entrega interna da loja;

    PlatformInternalDeliveryStrategy — entrega interna da plataforma;

    YangoDeliveryStrategy — integração com Yango;

    GeoDistanceDeliveryStrategy — cálculo baseado em coordenadas.

🔒 Segurança & Controlo de Acessos (JWT & RBAC)

Os endpoints estão protegidos por papéis rigorosos:

    CUSTOMER: catálogo, criação de pedidos, estimativa de taxas de entrega, reviews.

    SELLER: gestão de produtos, dashboard, visualização de entregas.

    ADMIN: supervisão de produtos, ordens e entregas.

    DELIVERY: painel de rotas e alteração de estados de entrega.

O token JWT é gerado no login e validado por JwtAuthenticationFilter em cada request.
💳 Precisão Monetária

Todos os valores financeiros (preços, subtotais, taxas de entrega) são processados e armazenados em cêntimos (inteiros de 64 bits — long), eliminando problemas de arredondamento de ponto flutuante (float/double).
🛍️ Checkout e Pagamentos

O fluxo de checkout (CheckoutService) orquestra:

    Criação da ordem (OrderService), com validação de dono do produto e stock disponível;

    Cálculo do frete via DeliveryStrategy;

    Criação de pagamento PENDING (PaymentService);

    Processamento no gateway (M-Pesa / e-Mola) via PaymentGatewayPort;

    Atualização do estado da ordem (PAID / CANCELLED) e do pagamento (SUCCESS / FAILED).

Callbacks assíncronos de pagamento são tratados por PaymentWebhookController, com validação de valor e provider.
📄 Documentação de Endpoints (API Reference)
🔐 Autenticação
Método	Endpoint	Descrição
POST	/api/auth/register	Registo de utilizador
POST	/api/auth/login	Login (retorna JWT)
📦 Produtos
Método	Endpoint	Roles	Descrição
GET	/api/products	Público	Listar produtos (filtros: nome, categoria, preço)
GET	/api/products/{id}	Público	Detalhe de produto
POST	/api/seller/products	SELLER	Criar produto
DELETE	/api/seller/products/{id}	SELLER	Remover produto
GET	/api/seller/products	SELLER	Listar produtos do vendedor
🛒 Pedidos e Checkout
Método	Endpoint	Roles	Descrição
POST	/api/orders	CUSTOMER	Criar ordem
POST	/api/checkout	CUSTOMER	Checkout completo (ordem + pagamento)
GET	/api/orders/{id}	CUSTOMER, ADMIN	Detalhe da ordem
💳 Pagamentos
Método	Endpoint	Descrição
POST	/api/payments/webhook	Callback de gateway (valida valor e provider)
🚚 Entregas e Geolocalização
Método	Endpoint	Roles	Descrição
POST	/api/delivery/fee-estimate	CUSTOMER, SELLER	Estimar taxa e distância
GET	/api/delivery	DELIVERY, ADMIN, SELLER	Listar entregas
PATCH	/api/delivery/{id}/status	DELIVERY, ADMIN	Atualizar estado da entrega

Exemplo — Estimar taxa de entrega:
http

POST /api/delivery/fee-estimate
Authorization: Bearer <JWT>
Content-Type: application/json

json

{
  "pickupLatitude": -25.9692,
  "pickupLongitude": 32.5732,
  "deliveryLatitude": -25.9553,
  "deliveryLongitude": 32.5892,
  "deliveryAddress": "Av. Julius Nyerere, Maputo"
}

Resposta (200 OK):
json

{
  "feeCents": 12500,
  "currency": "MZN",
  "distanceKm": 1.78
}

Exemplo — Atualizar estado da entrega:
http

PATCH /api/delivery/{id}/status
Authorization: Bearer <JWT>
Content-Type: application/json

json

{ "newStatus": "OUT_FOR_DELIVERY" }

    Estados válidos no domínio: PREPARING, DISPATCHED, OUT_FOR_DELIVERY, DELIVERED, CANCELLED.

⭐ Reviews
Método	Endpoint	Roles	Descrição
POST	/api/reviews	CUSTOMER	Adicionar review
GET	/api/products/{id}/reviews	Público	Listar reviews de produto
📊 Dashboard do Vendedor
Método	Endpoint	Roles	Descrição
GET	/api/seller/dashboard/products	SELLER	Produtos do vendedor
🗄️ Configuração da Base de Dados (PostgreSQL)

Certifique-se de que o servidor PostgreSQL está a correr localmente e execute:
sql

CREATE DATABASE progtech_store;
\c progtech_store

GRANT ALL ON SCHEMA public TO wesley;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO wesley;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO wesley;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO wesley;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO wesley;

As propriedades de conexão encontram-se em src/main/resources/application.yaml:
yaml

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

    ⚠️ Produção: não use ddl-auto: update nem credenciais em texto plano. Use validate e variáveis de ambiente (SPRING_DATASOURCE_PASSWORD, JWT_SECRET).

🏃 Como Executar o Projeto

    Clonar o repositório e aceder ao diretório:

bash

git clone <url-do-repositorio>
cd backend

    Configurar a base de dados (ver secção anterior).

    Executar a suíte de testes:

bash

./mvnw clean test

    Executar a aplicação em modo de desenvolvimento:

bash

./mvnw spring-boot:run

A API ficará disponível em http://localhost:8080.

    Recomendado: Java 21 (LTS). Para usar Java 21 num ambiente com múltiplas versões:
    bash

    JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./mvnw test

🧪 Testes & Cobertura

O projeto conta com testes automatizados abrangentes:
Tipo	Exemplos
Unitários	AuthServiceTest, CheckoutServiceTest, DeliveryFeeServiceTest, DeliveryServiceTest, InventoryServiceTest, OrderServiceTest, PaymentServiceTest, ProductServiceTest, ReviewServiceTest, SellerDashboardServiceTest, GeoDistanceDeliveryStrategyTest
Integração	DeliveryFeeControllerIntegrationTest, SecurityIntegrationTest, BackendApplicationTests

Para executar apenas os testes:
bash

./mvnw test

Para um teste específico:
bash

./mvnw test -Dtest=PaymentServiceTest

💡 Decisões Arquiteturais
Padrões de Design

    Strategy: DeliveryStrategy permite múltiplas implementações de cálculo/despacho de entrega, selecionadas via DeliveryStrategyResolver (que mapeia provider → bean Spring). O GeoDistanceDeliveryStrategy implementa a fórmula de Haversine.

    Adapter: cada gateway de pagamento (EmolaPaymentAdapter, MpesaPaymentAdapter) implementa PaymentGatewayPort, permitindo adicionar novos gateways sem alterar o domínio.

    Ports & Adapters: core/port/input (Use Cases) e core/port/output (Repositórios, Gateways, Strategies) definem contratos; adapter/ fornece implementações.

    Repository: portas expõem operações de domínio (findByProductId, findByOrderId, findByTransactionId), não CRUD genérico.

Imutabilidade e Records

Uso extensivo de record Java em:

    DTOs de entrada (CheckoutCommand, CreateOrderCommand, ProcessPaymentCommand);

    Resultados (CheckoutResult, FeeEstimateResult);

    Comandos (StockUpdateCommand, UpdateStatusCommand).

Isso garante thread-safety, imutabilidade e código mais limpo.
Tratamento de Exceções

    DomainException é a exceção base do domínio. Serviços e entidades lançam DomainException (ou subclasses) para violações de regra de negócio.

    Exceções de infraestrutura (IllegalArgumentException, IllegalStateException) são evitadas no core — o domínio não deve depender de tipos Java genéricos para erros de negócio.

Consistência de Estado

    Checkout: PaymentService marca o pagamento como FAILED em falha de gateway, e a ordem como CANCELLED; em sucesso, PAID e SUCCESS. O callback valida valor e provider antes de confirmar.

    Transações: OrderService.createOrder é @Transactional e valida stock antes de criar a ordem. O despacho (dispatchOrder) é um efeito externo e deve ser movido para um listener pós-commit (@TransactionalEventListener(phase = AFTER_COMMIT)).

👤 Autor

Desenvolvido por Wesley Agnaldo Semende.

    GitHub: @wesleysemende133

    Repositório: progtech_store_java

📄 Licença

Este projeto está sob a licença MIT. Consulte o arquivo LICENSE para mais detalhes.
