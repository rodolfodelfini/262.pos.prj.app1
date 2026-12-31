USE db_locacoes;

CREATE TABLE IF NOT EXISTS clientes (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    nome          VARCHAR(120)  NOT NULL,
    cpf           VARCHAR(11)   NOT NULL,
    email         VARCHAR(120)  NOT NULL,
    telefone      VARCHAR(20)   NULL,
    cnh           VARCHAR(11)   NOT NULL,
    validade_cnh  DATE          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_clientes_cpf UNIQUE (cpf),
    CONSTRAINT uk_clientes_cnh UNIQUE (cnh)
) ENGINE=InnoDB;

-- veiculo_id aponta para db_frota, mas sem FK: a validacao e feita pela API do frota-service.
-- placa, valor_diaria e percentual_multa_atraso sao copiados no momento da reserva,
-- para que mudancas de preco na frota nao alterem contratos ja feitos.
CREATE TABLE IF NOT EXISTS locacoes (
    id                        BIGINT         NOT NULL AUTO_INCREMENT,
    cliente_id                BIGINT         NOT NULL,
    veiculo_id                BIGINT         NOT NULL,
    veiculo_placa             VARCHAR(7)     NOT NULL,
    valor_diaria              DECIMAL(10,2)  NOT NULL,
    percentual_multa_atraso   DECIMAL(5,2)   NOT NULL,
    data_inicio               DATE           NOT NULL,
    data_fim_prevista         DATE           NOT NULL,
    data_retirada             DATE           NULL,
    data_devolucao            DATE           NULL,
    status                    VARCHAR(20)    NOT NULL DEFAULT 'RESERVADA',
    valor_diarias             DECIMAL(10,2)  NOT NULL,
    valor_multa               DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    valor_total               DECIMAL(10,2)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_locacoes_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT ck_locacoes_periodo CHECK (data_fim_prevista > data_inicio),
    CONSTRAINT ck_locacoes_status CHECK (status IN ('RESERVADA','EM_ANDAMENTO','FINALIZADA','CANCELADA')),
    INDEX ix_locacoes_veiculo_status (veiculo_id, status)
) ENGINE=InnoDB;
