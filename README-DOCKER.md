# Comanda Digital — Guia Completo Docker

## ✅ Pré-requisito único

**Docker Desktop** — https://www.docker.com/products/docker-desktop

Instale e abra. É o único software necessário. Java, Maven e MySQL ficam todos dentro dos containers.

---

## 🚀 Como subir o sistema

### Windows
Clique duplo em **`start.bat`**

### Mac / Linux
```bash
chmod +x start.sh
./start.sh
```

### Manual (qualquer sistema)
```bash
docker-compose up -d --build
```

---

## 🌐 Acessos

| O que | URL |
|-------|-----|
| **Sistema (frontend)** | http://localhost |
| **Swagger (API docs)** | http://localhost/swagger-ui/swagger-ui.html |
| **Banco (Adminer)** | http://localhost:8081 |

### Login
```
admin@email.com  /  senha123
```

---

## 💻 Acessar de outra máquina na mesma rede

**1.** Descubra o IP da máquina que está rodando o Docker:

```
Windows:  ipconfig
Mac/Linux: hostname -I
```

**2.** Na outra máquina, abra o navegador e acesse:
```
http://IP_DA_MAQUINA_HOST
```

Exemplo: `http://192.168.1.100`

> A outra máquina precisa estar na **mesma rede Wi-Fi ou cabo**.

---

## 🔧 Estrutura dos containers

```
┌─────────────────────────────────────────────┐
│              Rede Docker Interna             │
│                                              │
│  ┌──────────┐     ┌──────────┐              │
│  │  nginx   │────▶│   api    │              │
│  │ :80      │     │ :8080    │              │
│  └──────────┘     └──────────┘              │
│       │                │                    │
│       │           ┌────▼─────┐              │
│       │           │  mysql   │              │
│       │           │ :3306    │              │
│       │           └──────────┘              │
│  ┌────▼─────┐                               │
│  │ adminer  │                               │
│  │ :8081    │                               │
│  └──────────┘                               │
└─────────────────────────────────────────────┘
         ↑
    Acesso externo
    porta 80 e 8081
```

O **nginx** serve o frontend e faz proxy da API — sem problema de CORS.

---

## 📋 Comandos úteis

```bash
# Subir tudo (com rebuild)
docker-compose up -d --build

# Subir sem rebuild (mais rápido se o código não mudou)
docker-compose up -d

# Ver logs em tempo real
docker-compose logs -f api      # logs da API
docker-compose logs -f mysql    # logs do banco
docker-compose logs -f frontend # logs do nginx

# Ver status dos containers
docker-compose ps

# Parar tudo (mantém os dados)
docker-compose down

# Parar e apagar TODOS os dados
docker-compose down -v

# Reiniciar só a API após mudança no código
docker-compose up -d --build api

# Entrar dentro do container da API
docker exec -it comanda-api sh
```

---

## 🔐 Credenciais de teste

| Perfil | E-mail | Senha |
|--------|--------|-------|
| ADMIN | admin@email.com | senha123 |
| GERENTE | gerente@email.com | senha123 |
| COZINHEIRO | cozinha@email.com | senha123 |
| CLIENTE | cliente@email.com | senha123 |

### Banco de dados (Adminer em :8081)
```
Sistema:  MySQL
Servidor: mysql
Usuário:  comanda
Senha:    comanda123
Banco:    comanda_digital
```

---

## ⚠️ Solução de problemas

| Problema | Solução |
|----------|---------|
| Docker Desktop não abre | Reinicie o computador e abra o Docker Desktop antes de rodar |
| Porta 80 em uso | Mude no docker-compose: `"8090:80"` e acesse `:8090` |
| Porta 3306 em uso | Pare o XAMPP/MySQL local antes de subir |
| Sistema demora a abrir | Normal na 1ª vez — aguarde até 5 min para baixar imagens |
| Container reiniciando | `docker-compose logs api` para ver o erro |
| Dados sumidos | Use `down` sem `-v` para preservar dados |

---

## 📦 Levar para outra máquina

**Opção 1 — Copiar a pasta:**
1. Copie toda a pasta `comanda-digital` para um pendrive ou compartilhamento
2. Na outra máquina, instale o Docker Desktop
3. Execute `start.bat` ou `start.sh`

**Opção 2 — Git:**
```bash
git clone SEU_REPOSITORIO
cd comanda-digital
docker-compose up -d --build
```
