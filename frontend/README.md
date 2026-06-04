# Comanda Digital — Frontend Angular 17

Frontend SPA do sistema **Comanda Digital** (Dark Kitchen), desenvolvido em **Angular 17** com **Angular Material**, consumindo a API REST do backend Spring Boot.

## Stack

- **Angular 17.3** (standalone components, signals, control flow `@if`/`@for`)
- **TypeScript 5.4**
- **Angular Material** — biblioteca de componentes UI
- **Reactive Forms** — formulários reativos com validação
- **Angular Router** — roteamento com lazy loading
- **HttpInterceptor** — injeção automática de token JWT + tratamento global de erros
- **AuthGuard / RoleGuard** — proteção de rotas por autenticação e perfil
- **Chart.js + ng2-charts** — gráficos do dashboard

## Estrutura de pastas

```
src/app/
├── core/                          # Núcleo compartilhado
│   ├── models/models.ts           # Interfaces TypeScript (DTOs)
│   ├── services/                  # Services HTTP (1 por domínio)
│   ├── guards/                    # authGuard + roleGuard
│   └── interceptors/              # JWT + tratamento de erros
├── features/
│   ├── auth/                      # Login + Registro
│   ├── cliente/                   # Cardápio, Carrinho, Meus Pedidos
│   └── admin/                     # Dashboard, Pedidos, Cozinha, Pratos,
│                                  #   Ingredientes, Estoque, Fornecedores, Compras
├── app.config.ts                  # Providers (HttpClient, interceptors, router)
└── app.routes.ts                  # Rotas com guards e lazy loading
```

## Como executar

> Pré-requisito: Node.js 18+ e a API backend rodando em `http://localhost:8080`

```bash
# 1. Instalar dependências
npm install

# 2. Subir o servidor de desenvolvimento (com proxy para a API)
npm start
# ou: ng serve --proxy-config proxy.conf.json

# 3. Acessar
# http://localhost:4200
```

O arquivo `proxy.conf.json` redireciona as chamadas `/api/*` para `http://localhost:8080`, evitando problemas de CORS em desenvolvimento.

## Credenciais de teste

| Perfil    | E-mail              | Senha     |
|-----------|---------------------|-----------|
| Admin     | admin@email.com     | senha123  |
| Gerente   | gerente@email.com   | senha123  |
| Cozinheiro| cozinha@email.com   | senha123  |
| Cliente   | cliente@email.com   | senha123  |

## Build de produção

```bash
ng build
# Gera os arquivos estáticos em dist/comanda-digital
```

## Funcionalidades

### Área do Cliente
- Cardápio com filtro por categoria
- Carrinho com ajuste de quantidade e observações
- Checkout com 4 formas de pagamento (Dinheiro, Débito, Crédito, PIX)
- Acompanhamento de pedidos com timeline visual de status

### Área Administrativa
- Dashboard com KPIs e gráfico de pratos mais vendidos (Chart.js)
- Gestão de pedidos com avanço de status
- Painel da cozinha (Kanban) com atualização automática
- CRUD de pratos com ficha técnica (FormArray dinâmico)
- CRUD de ingredientes
- Controle de estoque com alertas
- Fornecedores e pedidos de compra

> O menu lateral é filtrado dinamicamente conforme o perfil do usuário logado (RoleGuard).
