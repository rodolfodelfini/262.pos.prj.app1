-- APAGA os dados dos dois bancos e recria a carga inicial. Executar na pasta scripts.
DROP TABLE IF EXISTS db_locacoes.locacoes;
DROP TABLE IF EXISTS db_locacoes.clientes;
DROP TABLE IF EXISTS db_frota.veiculos;
DROP TABLE IF EXISTS db_frota.categorias;
SOURCE schema-frota.sql;
SOURCE schema-locacoes.sql;
SOURCE data-frota.sql;
SOURCE data-locacoes.sql;
