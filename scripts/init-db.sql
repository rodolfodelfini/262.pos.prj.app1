-- Bancos e usuarios de aplicacao (executar como root)
CREATE DATABASE IF NOT EXISTS db_frota CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS db_locacoes CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Senhas de laboratorio, documentadas no README
CREATE USER IF NOT EXISTS 'usr_frota'@'localhost' IDENTIFIED BY 'lab_frota_123';
CREATE USER IF NOT EXISTS 'usr_locacoes'@'localhost' IDENTIFIED BY 'lab_locacoes_123';

-- Privilegio minimo: cada usuario so manipula dados do proprio banco, sem DDL
GRANT SELECT, INSERT, UPDATE, DELETE ON db_frota.* TO 'usr_frota'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON db_locacoes.* TO 'usr_locacoes'@'localhost';
FLUSH PRIVILEGES;
