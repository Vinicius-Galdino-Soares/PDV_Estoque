-- 1. Usuário Administrador (Login: admin | Senha: 123)
INSERT INTO tb_usuario (nome, login, senha, perfil, ativo)
VALUES ('Administrador Master', 'admin', '$2a$10$w8T9J5jR1YlM3k.P3aL1eeF3O.uT9aEaE8Y0E8u0zT9aEaE8Y0E8u', 'ADMIN', true)
ON CONFLICT (login) DO NOTHING;

-- 2. Produtos de Exemplo para o PDV
INSERT INTO tb_produto (codigo_barras, descricao, preco_custo, preco_venda, estoque_atual, ativo)
VALUES 
    ('7891000000011', 'Refrigerante Coca-Cola 2L', 6.50, 10.50, 50.000, true),
    ('7891000000028', 'Cerveja Heineken Long Neck 330ml', 4.20, 7.50, 120.000, true),
    ('7891000000035', 'Água Mineral sem Gás 500ml', 0.80, 2.50, 200.000, true),
    ('7891000000042', 'Salgadinho Doritos 140g', 5.00, 9.90, 40.000, true),
    ('7891000000059', 'Chocolate Bis Ao Leite 126g', 3.50, 6.90, 80.000, true),
    ('7891000000066', 'Sabão em Pó Omo 1kg', 11.00, 18.90, 30.000, true)
ON CONFLICT (codigo_barras) DO NOTHING;