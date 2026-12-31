USE db_frota;

CREATE TABLE IF NOT EXISTS categorias (
    id                       BIGINT        NOT NULL AUTO_INCREMENT,
    nome                     VARCHAR(60)   NOT NULL,
    descricao                VARCHAR(255)  NULL,
    valor_diaria             DECIMAL(10,2) NOT NULL,
    percentual_multa_atraso  DECIMAL(5,2)  NOT NULL DEFAULT 20.00,
    PRIMARY KEY (id),
    CONSTRAINT uk_categorias_nome UNIQUE (nome),
    CONSTRAINT ck_categorias_diaria CHECK (valor_diaria > 0),
    CONSTRAINT ck_categorias_multa CHECK (percentual_multa_atraso >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS veiculos (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    placa           VARCHAR(7)   NOT NULL,
    marca           VARCHAR(50)  NOT NULL,
    modelo          VARCHAR(80)  NOT NULL,
    ano             INT          NOT NULL,
    quilometragem   INT          NOT NULL DEFAULT 0,
    status          VARCHAR(20)  NOT NULL DEFAULT 'DISPONIVEL',
    categoria_id    BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_veiculos_placa UNIQUE (placa),
    CONSTRAINT fk_veiculos_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id),
    CONSTRAINT ck_veiculos_km CHECK (quilometragem >= 0),
    CONSTRAINT ck_veiculos_status CHECK (status IN ('DISPONIVEL','RESERVADO','LOCADO','MANUTENCAO','INATIVO')),
    INDEX ix_veiculos_status (status)
) ENGINE=InnoDB;
