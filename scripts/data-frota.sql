USE db_frota;

INSERT IGNORE INTO categorias (id, nome, descricao, valor_diaria, percentual_multa_atraso) VALUES
    (1, 'Econômico',     'Compactos 1.0 para uso urbano',        110.00, 20.00),
    (2, 'Intermediário', 'Hatches e sedãs 1.3 a 1.6',            160.00, 20.00),
    (3, 'SUV',           'Utilitários esportivos automáticos',   240.00, 25.00),
    (4, 'Picape',        'Picapes para carga e estrada',         290.00, 25.00),
    (5, 'Executivo',     'Sedãs premium',                        420.00, 30.00);

INSERT IGNORE INTO veiculos (id, placa, marca, modelo, ano, quilometragem, status, categoria_id) VALUES
    (1, 'RSA1B23', 'Fiat',       'Mobi Like 1.0',      2024, 18250, 'DISPONIVEL', 1),
    (2, 'RTB2C34', 'Renault',    'Kwid Zen 1.0',       2023, 32400, 'LOCADO',     1),
    (3, 'RUC3D45', 'Chevrolet',  'Onix Plus 1.0T',     2024, 15100, 'DISPONIVEL', 2),
    (4, 'RVD4E56', 'Toyota',     'Yaris Sedan 1.5',    2023, 27890, 'RESERVADO',  2),
    (5, 'RWE5F67', 'Volkswagen', 'T-Cross 200 TSI',    2025,  9800, 'DISPONIVEL', 3),
    (6, 'RXF6G78', 'Fiat',       'Toro Volcano',       2024, 21300, 'MANUTENCAO', 4),
    (7, 'RYG7H89', 'Toyota',     'Corolla Altis',      2025,  6400, 'DISPONIVEL', 5);
