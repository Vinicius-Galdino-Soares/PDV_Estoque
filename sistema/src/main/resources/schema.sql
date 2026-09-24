-- Tabela de Usuários
CREATE TABLE IF NOT EXISTS tb_usuario (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL, -- 'ADMIN', 'OPERADOR', etc.
    ativo BOOLEAN DEFAULT TRUE
);

-- Tabela de Produtos
CREATE TABLE IF NOT EXISTS tb_produto (
    id BIGSERIAL PRIMARY KEY,
    codigo_barras VARCHAR(50) UNIQUE,
    descricao VARCHAR(150) NOT NULL,
    preco_custo NUMERIC(10,2),
    preco_venda NUMERIC(10,2) NOT NULL,
    estoque_atual NUMERIC(10,3) DEFAULT 0,
    ativo BOOLEAN DEFAULT TRUE
);