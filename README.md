# 🍳 Comanda Digital — Sistema de Pedidos para Dark Kitchen

Sistema full-stack de gestão de pedidos para uma **Dark Kitchen** (cozinha exclusiva para delivery), desenvolvido como trabalho acadêmico.

## 📋 Sobre o projeto

A Comanda Digital gerencia todo o ciclo operacional de uma cozinha de delivery:
- **Clientes** acessam o cardápio, montam pedidos, escolhem forma de pagamento e acompanham o status em tempo real.
- **Cozinha / Administração** gerenciam pratos, fichas técnicas, recebem e processam pedidos, controlam estoque, fornecedores e compras.

## 🛠 Stack tecnológica

### Backend
- **Java 17** + **Spring Boot 3.2.5**
- **Spring Security** + **JWT** (autenticação stateless)
- **Spring Data JPA** + **Hibernate**
- **Bean Validation** (validação de DTOs)
- **Flyway** (versionamento do banco)
- **Swagger / OpenAPI** (documentação da API)
- **MySQL 8**
- **Maven**

### Frontend
- **Angular 17** + **TypeScript**
- **Angular Material** (componentes UI)
- **Reactive Forms** (formulários reativos)
- **Angular Router** (com lazy loading)
- **HttpInterceptor** (JWT + tratamento de erros)
- **AuthGuard / RoleGuard** (proteção de rotas por perfil)
- **Chart.js** (gráficos do dashboard)

## 📂 Estrutura do repositório

```
comanda-digital/
├── src/                       # Backend Java (Spring Boot)
│   └── main/
│       ├── java/com/comandadigital/
│       │   ├── controller/    # Endpoints REST
│       │   ├── service/       # Regras de negócio
│       │   ├── repository/    # Acesso a dados (JPA)
│       │   ├── entity/        # Entidades JPA
│       │   ├── dto/           # Objetos de transferência
│       │   ├── config/        # Configurações + Security + JWT
│       │   ├── exception/     # Tratamento global de erros
│       │   └── validation/    # Validadores customizados (ex: CNPJ)
│       └── resources/
│           └── db/migration/  # Migrations Flyway (V1, V2, V3)
├── frontend/                  # Frontend Angular 17
│   └── src/app/
│       ├── core/              # Models, services, guards, interceptors
│       └── features/          # auth, cliente, admin
├── docker-compose.yml         # Orquestração (MySQL + API + Frontend + Adminer)
├── Dockerfile                 # Build da API
└── seed_docker.sql            # Dados iniciais
```

## 🔐 Perfis de acesso

| Perfil      | Permissões |
|-------------|-----------|
| **ADMIN**   | Acesso total ao sistema |
| **GERENTE** | Gestão operacional (exceto usuários internos) |
| **COZINHEIRO** | Dashboard, pedidos e cozinha |
| **CLIENTE** | Cardápio, pedidos próprios |

### Credenciais de teste

| Perfil    | E-mail              | Senha     |
|-----------|---------------------|-----------|
| Admin     | admin@email.com     | senha123  |
| Gerente   | gerente@email.com   | senha123  |
| Cozinheiro| cozinha@email.com   | senha123  |
| Cliente   | cliente@email.com   | senha123  |

## 🚀 Como executar

### Backend (Maven)
```bash
mvn clean install
mvn spring-boot:run
# API em http://localhost:8080
# Swagger em http://localhost:8080/swagger-ui.html
```

### Frontend (Angular)
```bash
cd frontend
npm install
npm start
# App em http://localhost:4200
```

## 📐 Regras de negócio implementadas

- **Cálculo de custo** da ficha técnica: `Σ(quantidade × fator_correção × custo_unitário) / rendimento`
- **Food Cost %**: `(custo / preço_venda) × 100` — alerta acima de 35%
- **Baixa automática de estoque** ao confirmar pedido (`@Transactional`)
- **Estorno de estoque** ao cancelar pedido já confirmado
- **Cancelamento** após início do preparo restrito a ADMIN/GERENTE
- **Exclusão lógica** (status INATIVO, nunca DELETE físico)
- **Validação de CNPJ** customizada
- **E-mail único** (retorno 409 Conflict)
- **Cardápio público** exibe apenas pratos ATIVOS com ficha técnica

## 📄 Documentação da API

Com a aplicação rodando, acesse o **Swagger UI**:
```
http://localhost:8080/swagger-ui.html
```

---

*Projeto acadêmico — Desenvolvimento Full-Stack*
