SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS usuario (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(150) NOT NULL,
    email      VARCHAR(200) NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    perfil     ENUM('ADMIN','GERENTE','COZINHEIRO','CLIENTE') NOT NULL DEFAULT 'CLIENTE',
    telefone   VARCHAR(20)  NULL,
    endereco   VARCHAR(300) NULL,
    status     ENUM('ATIVO','INATIVO') NOT NULL DEFAULT 'ATIVO',
    CONSTRAINT pk_usuario    PRIMARY KEY (id),
    CONSTRAINT uq_usuario_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS categoria (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(100) NOT NULL,
    descricao VARCHAR(300) NULL,
    status    ENUM('ATIVO','INATIVO') NOT NULL DEFAULT 'ATIVO',
    CONSTRAINT pk_categoria      PRIMARY KEY (id),
    CONSTRAINT uq_categoria_nome UNIQUE (nome)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS prato (
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    nome         VARCHAR(150)   NOT NULL,
    descricao    TEXT           NULL,
    preco_venda  DECIMAL(10,2)  NOT NULL,
    status       ENUM('ATIVO','PAUSADO','INATIVO') NOT NULL DEFAULT 'INATIVO',
    categoria_id BIGINT         NOT NULL,
    CONSTRAINT pk_prato           PRIMARY KEY (id),
    CONSTRAINT fk_prato_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ingrediente (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(150)  NOT NULL,
    unidade_medida VARCHAR(10)   NOT NULL,
    custo_unitario DECIMAL(10,4) NOT NULL,
    status         ENUM('ATIVO','INATIVO') NOT NULL DEFAULT 'ATIVO',
    CONSTRAINT pk_ingrediente PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ficha_tecnica (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    prato_id          BIGINT        NOT NULL,
    rendimento        DECIMAL(10,3) NOT NULL,
    custo_total       DECIMAL(10,4) NULL,
    food_cost_percent DECIMAL(5,2)  NULL,
    CONSTRAINT pk_ficha_tecnica       PRIMARY KEY (id),
    CONSTRAINT uq_ficha_tecnica_prato UNIQUE (prato_id),
    CONSTRAINT fk_ficha_tecnica_prato FOREIGN KEY (prato_id) REFERENCES prato(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ficha_tecnica_item (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    ficha_tecnica_id BIGINT        NOT NULL,
    ingrediente_id   BIGINT        NOT NULL,
    quantidade       DECIMAL(10,3) NOT NULL,
    fator_correcao   DECIMAL(5,3)  NOT NULL DEFAULT 1.000,
    CONSTRAINT pk_ficha_tecnica_item        PRIMARY KEY (id),
    CONSTRAINT fk_fti_ficha_tecnica         FOREIGN KEY (ficha_tecnica_id) REFERENCES ficha_tecnica(id) ON DELETE CASCADE,
    CONSTRAINT fk_fti_ingrediente           FOREIGN KEY (ingrediente_id)   REFERENCES ingrediente(id),
    CONSTRAINT uq_fti_ficha_ingrediente     UNIQUE (ficha_tecnica_id, ingrediente_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fornecedor (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    razao_social VARCHAR(200) NOT NULL,
    cnpj         VARCHAR(14)  NULL,
    telefone     VARCHAR(20)  NULL,
    email        VARCHAR(200) NULL,
    status       ENUM('ATIVO','INATIVO') NOT NULL DEFAULT 'ATIVO',
    CONSTRAINT pk_fornecedor      PRIMARY KEY (id),
    CONSTRAINT uq_fornecedor_cnpj UNIQUE (cnpj)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pedido (
    id                  BIGINT        NOT NULL AUTO_INCREMENT,
    usuario_id          BIGINT        NOT NULL,
    status              ENUM('RECEBIDO','CONFIRMADO','EM_PREPARO','PRONTO','SAIU_ENTREGA','FINALIZADO','CANCELADO') NOT NULL DEFAULT 'RECEBIDO',
    valor_total         DECIMAL(10,2) NOT NULL,
    endereco_entrega    VARCHAR(300)  NULL,
    criado_em           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_pedido         PRIMARY KEY (id),
    CONSTRAINT fk_pedido_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pedido_item (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    pedido_id      BIGINT        NOT NULL,
    prato_id       BIGINT        NOT NULL,
    quantidade     INT           NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    subtotal       DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_pedido_item        PRIMARY KEY (id),
    CONSTRAINT fk_pedido_item_pedido FOREIGN KEY (pedido_id) REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_pedido_item_prato  FOREIGN KEY (prato_id)  REFERENCES prato(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS estoque_movimentacao (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    ingrediente_id BIGINT        NOT NULL,
    fornecedor_id  BIGINT        NULL,
    tipo           ENUM('ENTRADA','SAIDA','ESTORNO') NOT NULL,
    quantidade     DECIMAL(10,3) NOT NULL,
    observacao     VARCHAR(300)  NULL,
    criado_em      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_estoque_mov             PRIMARY KEY (id),
    CONSTRAINT fk_estoque_mov_ingrediente FOREIGN KEY (ingrediente_id) REFERENCES ingrediente(id),
    CONSTRAINT fk_estoque_mov_fornecedor  FOREIGN KEY (fornecedor_id)  REFERENCES fornecedor(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fornecedor_produto (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    fornecedor_id  BIGINT        NOT NULL,
    ingrediente_id BIGINT        NOT NULL,
    preco          DECIMAL(10,4) NOT NULL,
    unidade_venda  VARCHAR(20)   NOT NULL,
    preferencial   TINYINT(1)    NOT NULL DEFAULT 0,
    criado_em      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_fornecedor_produto     PRIMARY KEY (id),
    CONSTRAINT uq_fornecedor_ingrediente UNIQUE (fornecedor_id, ingrediente_id),
    CONSTRAINT fk_fp_fornecedor          FOREIGN KEY (fornecedor_id)  REFERENCES fornecedor(id) ON DELETE CASCADE,
    CONSTRAINT fk_fp_ingrediente         FOREIGN KEY (ingrediente_id) REFERENCES ingrediente(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pedido_compra (
    id                    BIGINT        NOT NULL AUTO_INCREMENT,
    fornecedor_id         BIGINT        NOT NULL,
    status                ENUM('RASCUNHO','ENVIADO','RECEBIDO','CANCELADO') NOT NULL DEFAULT 'RASCUNHO',
    valor_total           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    usuario_id            BIGINT        NOT NULL,
    observacoes           VARCHAR(500)  NULL,
    data_prevista_entrega DATETIME      NULL,
    data_recebimento      DATETIME      NULL,
    criado_em             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_pedido_compra   PRIMARY KEY (id),
    CONSTRAINT fk_pc_fornecedor   FOREIGN KEY (fornecedor_id) REFERENCES fornecedor(id),
    CONSTRAINT fk_pc_usuario      FOREIGN KEY (usuario_id)    REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pedido_compra_item (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    pedido_compra_id BIGINT        NOT NULL,
    ingrediente_id   BIGINT        NOT NULL,
    quantidade       DECIMAL(10,3) NOT NULL,
    preco_unitario   DECIMAL(10,4) NOT NULL,
    subtotal         DECIMAL(10,2) NOT NULL,
    observacoes      VARCHAR(300)  NULL,
    CONSTRAINT pk_pedido_compra_item PRIMARY KEY (id),
    CONSTRAINT fk_pci_pedido_compra  FOREIGN KEY (pedido_compra_id) REFERENCES pedido_compra(id) ON DELETE CASCADE,
    CONSTRAINT fk_pci_ingrediente    FOREIGN KEY (ingrediente_id)   REFERENCES ingrediente(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;
