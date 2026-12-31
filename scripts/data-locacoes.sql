USE db_locacoes;

-- Pessoas e documentos ficticios
INSERT IGNORE INTO clientes (id, nome, cpf, email, telefone, cnh, validade_cnh) VALUES
    (1, 'Ana Exemplo',     '52998224725', 'ana@example.com',     '61900000001', '00000000001', '2029-05-10'),
    (2, 'Bruno Exemplo',   '11144477735', 'bruno@example.com',   '61900000002', '00000000002', '2030-01-22'),
    (3, 'Carla Exemplo',   '39053344705', 'carla@example.com',   '61900000003', '00000000003', '2028-11-03'),
    (4, 'Diego Exemplo',   '12345678909', 'diego@example.com',   '61900000004', '00000000004', '2031-07-18'),
    (5, 'Elisa Exemplo',   '98765432100', 'elisa@example.com',   '61900000005', '00000000005', '2024-02-01');

-- Cliente 5 tem CNH vencida de proposito, para testar a recusa.
-- Locacao 1 esta em andamento (veiculo 2 LOCADO) e a 2 reservada (veiculo 4 RESERVADO).
INSERT IGNORE INTO locacoes (id, cliente_id, veiculo_id, veiculo_placa, valor_diaria, percentual_multa_atraso,
                             data_inicio, data_fim_prevista, data_retirada, data_devolucao, status,
                             valor_diarias, valor_multa, valor_total) VALUES
    (1, 1, 2, 'RTB2C34', 110.00, 20.00, '2026-12-20', '2026-12-27', '2026-12-20', NULL,         'EM_ANDAMENTO',  770.00,   0.00,  770.00),
    (2, 2, 4, 'RVD4E56', 160.00, 20.00, '2027-02-10', '2027-02-15', NULL,         NULL,         'RESERVADA',     800.00,   0.00,  800.00),
    (3, 3, 5, 'RWE5F67', 240.00, 25.00, '2026-11-02', '2026-11-05', '2026-11-02', '2026-11-05', 'FINALIZADA',    720.00,   0.00,  720.00),
    (4, 4, 1, 'RSA1B23', 110.00, 20.00, '2026-11-10', '2026-11-14', '2026-11-10', '2026-11-16', 'FINALIZADA',    440.00, 264.00,  704.00),
    (5, 1, 7, 'RYG7H89', 420.00, 30.00, '2026-12-01', '2026-12-03', NULL,         NULL,         'CANCELADA',     840.00,   0.00,  840.00);
