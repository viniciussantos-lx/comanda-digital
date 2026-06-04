-- ================================================================
-- V3__alter_tables.sql — Adiciona colunas extras e ativa pratos
-- ================================================================

-- Categoria: coluna ordem
ALTER TABLE categoria
    ADD COLUMN IF NOT EXISTS ordem INT NOT NULL DEFAULT 0;

UPDATE categoria SET ordem = 1 WHERE nome = 'Entradas';
UPDATE categoria SET ordem = 2 WHERE nome = 'Pratos Principais';
UPDATE categoria SET ordem = 3 WHERE nome = 'Massas';
UPDATE categoria SET ordem = 4 WHERE nome = 'Grelhados';
UPDATE categoria SET ordem = 5 WHERE nome = 'Sobremesas';
UPDATE categoria SET ordem = 6 WHERE nome = 'Bebidas';

-- Prato: colunas extras
ALTER TABLE prato
    ADD COLUMN IF NOT EXISTS foto_url        VARCHAR(500) NULL,
    ADD COLUMN IF NOT EXISTS tempo_preparo_min INT        NULL;

-- Ingrediente: sku e estoque_minimo
ALTER TABLE ingrediente
    ADD COLUMN IF NOT EXISTS sku            VARCHAR(50)   NULL,
    ADD COLUMN IF NOT EXISTS estoque_minimo DECIMAL(10,3) NOT NULL DEFAULT 0;

UPDATE ingrediente SET sku = CONCAT('ING-', LPAD(id, 3, '0')), estoque_minimo = CASE
    WHEN unidade_medida IN ('KG','L') THEN 2.000
    WHEN unidade_medida = 'UN'        THEN 10.000
    ELSE 1.000
END;

ALTER TABLE ingrediente ADD CONSTRAINT uq_ingrediente_sku UNIQUE (sku);

-- FichaTecnica: modo_preparo
ALTER TABLE ficha_tecnica
    ADD COLUMN IF NOT EXISTS modo_preparo TEXT NULL;

-- Pedido: observacoes e motivo_cancelamento
ALTER TABLE pedido
    ADD COLUMN IF NOT EXISTS observacoes         VARCHAR(500) NULL,
    ADD COLUMN IF NOT EXISTS motivo_cancelamento VARCHAR(500) NULL;

-- PedidoItem: observacoes por item
ALTER TABLE pedido_item
    ADD COLUMN IF NOT EXISTS observacoes VARCHAR(300) NULL;

-- EstoqueMovimentacao: campos extras
ALTER TABLE estoque_movimentacao
    ADD COLUMN IF NOT EXISTS pedido_id      BIGINT        NULL,
    ADD COLUMN IF NOT EXISTS usuario_id     BIGINT        NULL,
    ADD COLUMN IF NOT EXISTS lote           VARCHAR(100)  NULL,
    ADD COLUMN IF NOT EXISTS validade       DATE          NULL,
    ADD COLUMN IF NOT EXISTS custo_unitario DECIMAL(10,4) NULL,
    ADD COLUMN IF NOT EXISTS motivo         VARCHAR(20)   NULL;

UPDATE estoque_movimentacao SET motivo = CASE tipo
    WHEN 'ENTRADA' THEN 'COMPRA'
    WHEN 'SAIDA'   THEN 'VENDA'
    WHEN 'ESTORNO' THEN 'ESTORNO'
    ELSE 'AJUSTE'
END WHERE motivo IS NULL;

ALTER TABLE estoque_movimentacao
    ADD CONSTRAINT IF NOT EXISTS fk_estmov_pedido  FOREIGN KEY (pedido_id)  REFERENCES pedido(id)  ON DELETE SET NULL,
    ADD CONSTRAINT IF NOT EXISTS fk_estmov_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE SET NULL;

-- Ativar os 5 pratos que já têm ficha técnica
UPDATE prato p
INNER JOIN ficha_tecnica ft ON ft.prato_id = p.id
SET p.status = 'ATIVO'
WHERE p.status = 'INATIVO';
