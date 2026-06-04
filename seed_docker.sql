-- ================================================================
-- seed_docker.sql — Dados iniciais para ambiente Docker
-- Execute: docker exec -i comanda-mysql mysql -u comanda -pcomanda123 comanda_digital < seed_docker.sql
-- ================================================================

-- USUARIOS (senha: senha123)
INSERT IGNORE INTO usuario (nome, email, senha_hash, perfil, status) VALUES
('Administrador',    'admin@email.com',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN',      'ATIVO'),
('Gerente Geral',    'gerente@email.com',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'GERENTE',    'ATIVO'),
('Cozinheiro Chefe', 'cozinha@email.com',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'COZINHEIRO', 'ATIVO'),
('Cliente Teste',    'cliente@email.com',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE',    'ATIVO');

-- CATEGORIAS (com campo ordem)
INSERT IGNORE INTO categoria (nome, descricao, ordem, status) VALUES
('Entradas',          'Porções e petiscos para começar',         1, 'ATIVO'),
('Pratos Principais', 'Pratos quentes e refeições completas',    2, 'ATIVO'),
('Massas',            'Macarrão, lasanha e risotos',             3, 'ATIVO'),
('Grelhados',         'Carnes e frutos do mar na brasa',         4, 'ATIVO'),
('Sobremesas',        'Doces e sobremesas artesanais',           5, 'ATIVO'),
('Bebidas',           'Sucos, refrigerantes e drinks',           6, 'ATIVO');

-- INGREDIENTES
INSERT IGNORE INTO ingrediente (nome, unidade_medida, custo_unitario, estoque_minimo, status) VALUES
('Frango (peito)',         'KG',  18.90,  5.000, 'ATIVO'),
('Carne bovina (patinho)', 'KG',  35.00,  3.000, 'ATIVO'),
('Salmão filé',            'KG',  65.00,  2.000, 'ATIVO'),
('Ovo',                    'UN',   0.80, 30.000, 'ATIVO'),
('Macarrão espaguete',     'KG',   8.50,  2.000, 'ATIVO'),
('Arroz agulhinha',        'KG',   4.20,  5.000, 'ATIVO'),
('Farinha de trigo',       'KG',   3.80,  3.000, 'ATIVO'),
('Feijão carioca',         'KG',   7.00,  3.000, 'ATIVO'),
('Queijo muçarela',        'KG',  32.00,  2.000, 'ATIVO'),
('Creme de leite',         'UN',   4.50, 10.000, 'ATIVO'),
('Manteiga',               'KG',  38.00,  1.000, 'ATIVO'),
('Leite integral',         'L',    4.00,  5.000, 'ATIVO'),
('Alho',                   'KG',  20.00,  1.000, 'ATIVO'),
('Cebola',                 'KG',   4.50,  3.000, 'ATIVO'),
('Tomate',                 'KG',   6.00,  3.000, 'ATIVO'),
('Alface americana',       'UN',   3.50,  5.000, 'ATIVO'),
('Batata inglesa',         'KG',   5.00,  5.000, 'ATIVO'),
('Brócolis',               'KG',   8.00,  2.000, 'ATIVO'),
('Azeite extra virgem',    'L',   28.00,  1.000, 'ATIVO'),
('Sal refinado',           'KG',   2.00,  2.000, 'ATIVO'),
('Pimenta-do-reino',       'KG',  80.00,  0.500, 'ATIVO'),
('Molho de tomate',        'UN',   4.00, 10.000, 'ATIVO'),
('Embalagem marmita G',    'UN',   1.20, 50.000, 'ATIVO'),
('Embalagem marmita P',    'UN',   0.90, 50.000, 'ATIVO');

-- FORNECEDORES
INSERT IGNORE INTO fornecedor (razao_social, cnpj, telefone, email, status) VALUES
('Distribuidora FrioCerto Ltda', '12345678000190', '11987654321', 'contato@friocerto.com.br',   'ATIVO'),
('Hortifruti São Jorge ME',      '98765432000110', '11976543210', 'pedidos@saojorge.com.br',    'ATIVO'),
('Temperos e Cia Distribuidora', '11223344000155', '11965432109', 'vendas@temperosecia.com.br', 'ATIVO');

-- PRATOS
INSERT IGNORE INTO prato (nome, descricao, preco_venda, status, categoria_id) VALUES
('Frango Grelhado com Legumes', 'Peito de frango grelhado com brócolis e cenoura no vapor',        38.90, 'INATIVO', 4),
('Espaguete à Bolonhesa',       'Macarrão al dente com molho de carne moída e tomate fresco',      42.00, 'INATIVO', 3),
('Salmão Grelhado',             'Filé de salmão grelhado com azeite e ervas',                      68.90, 'INATIVO', 4),
('Frango à Parmegiana',         'Frango empanado coberto com molho de tomate e queijo muçarela',   45.90, 'INATIVO', 2),
('Omelete de Legumes',          'Omelete cremosa com brócolis, cebola e queijo',                   28.90, 'INATIVO', 2);

-- FICHAS TÉCNICAS
INSERT IGNORE INTO ficha_tecnica (prato_id, rendimento, custo_total, food_cost_percent) VALUES
(1, 1.000, 11.06, 28.43),
(2, 1.000, 13.11, 31.21),
(3, 1.000, 22.08, 32.05),
(4, 1.000, 16.97, 36.97),
(5, 1.000,  8.38, 28.99);

-- ITENS DAS FICHAS
INSERT IGNORE INTO ficha_tecnica_item (ficha_tecnica_id, ingrediente_id, quantidade, fator_correcao) VALUES
(1,1,0.300,1.150),(1,18,0.150,1.100),(1,19,0.020,1.000),(1,20,0.005,1.000),(1,23,1.000,1.000),
(2,5,0.200,1.000),(2,2,0.150,1.100),(2,22,0.150,1.000),(2,14,0.050,1.200),(2,13,0.010,1.100),(2,19,0.015,1.000),(2,23,1.000,1.000),
(3,3,0.250,1.200),(3,6,0.150,1.000),(3,18,0.100,1.100),(3,19,0.025,1.000),(3,20,0.005,1.000),(3,23,1.000,1.000),
(4,1,0.250,1.150),(4,7,0.050,1.000),(4,4,1.000,1.000),(4,22,0.100,1.000),(4,9,0.080,1.000),(4,6,0.150,1.000),(4,17,0.150,1.150),(4,23,1.000,1.000),
(5,4,3.000,1.000),(5,18,0.100,1.100),(5,14,0.050,1.200),(5,9,0.040,1.000),(5,11,0.020,1.000),(5,20,0.003,1.000),(5,24,1.000,1.000);

-- ESTOQUE INICIAL
INSERT IGNORE INTO estoque_movimentacao (ingrediente_id, fornecedor_id, tipo, quantidade, observacao) VALUES
(1,1,'ENTRADA',20.000,'Estoque inicial'),(2,1,'ENTRADA',10.000,'Estoque inicial'),
(3,1,'ENTRADA',5.000,'Estoque inicial'),(4,1,'ENTRADA',60.000,'Estoque inicial'),
(5,1,'ENTRADA',8.000,'Estoque inicial'),(6,2,'ENTRADA',15.000,'Estoque inicial'),
(7,1,'ENTRADA',10.000,'Estoque inicial'),(8,2,'ENTRADA',10.000,'Estoque inicial'),
(9,1,'ENTRADA',5.000,'Estoque inicial'),(10,1,'ENTRADA',20.000,'Estoque inicial'),
(11,1,'ENTRADA',3.000,'Estoque inicial'),(12,1,'ENTRADA',10.000,'Estoque inicial'),
(13,3,'ENTRADA',3.000,'Estoque inicial'),(14,2,'ENTRADA',8.000,'Estoque inicial'),
(15,2,'ENTRADA',8.000,'Estoque inicial'),(16,2,'ENTRADA',10.000,'Estoque inicial'),
(17,2,'ENTRADA',10.000,'Estoque inicial'),(18,2,'ENTRADA',5.000,'Estoque inicial'),
(19,3,'ENTRADA',3.000,'Estoque inicial'),(20,3,'ENTRADA',5.000,'Estoque inicial'),
(21,3,'ENTRADA',2.000,'Estoque inicial'),(22,3,'ENTRADA',20.000,'Estoque inicial'),
(23,1,'ENTRADA',100.000,'Estoque inicial'),(24,1,'ENTRADA',100.000,'Estoque inicial');

-- ATIVAR PRATOS QUE TÊM FICHA TÉCNICA
UPDATE prato p
INNER JOIN ficha_tecnica ft ON ft.prato_id = p.id
SET p.status = 'ATIVO'
WHERE p.status = 'INATIVO';
