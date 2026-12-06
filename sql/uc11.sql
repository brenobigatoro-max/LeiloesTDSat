-- LeiloesTDSat - Atividade 3 - Breno Bigatoro
-- Estrutura e dados existentes em uc11.produtos.
-- O script preserva os registros que ja existem com o mesmo ID.
CREATE DATABASE IF NOT EXISTS uc11 CHARACTER SET utf8mb4;
USE uc11;
SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS produtos (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nome TEXT DEFAULT NULL,
    valor INT DEFAULT NULL,
    status TEXT DEFAULT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
START TRANSACTION;
INSERT INTO produtos (id, nome, valor, status) VALUES (2, 'PS4', 1500, 'Vendido') ON DUPLICATE KEY UPDATE id = id;
INSERT INTO produtos (id, nome, valor, status) VALUES (3, 'Xbox 360', 800, 'Vendido') ON DUPLICATE KEY UPDATE id = id;
INSERT INTO produtos (id, nome, valor, status) VALUES (4, 'Iphone 12', 4800, 'Vendido') ON DUPLICATE KEY UPDATE id = id;
INSERT INTO produtos (id, nome, valor, status) VALUES (5, 'PS2', 400, 'A Venda') ON DUPLICATE KEY UPDATE id = id;
COMMIT;
