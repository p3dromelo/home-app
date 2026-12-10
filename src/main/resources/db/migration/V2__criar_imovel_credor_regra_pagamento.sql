CREATE TABLE credor (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE
);

INSERT INTO credor (nome) VALUES ('Construtora'), ('Webropay');

CREATE TABLE imovel (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    empreendimento VARCHAR(150),
    torre VARCHAR(30),
    andar INTEGER,
    numero_unidade VARCHAR(20),
    data_entrega_prevista DATE,
    valor_total NUMERIC(14,2) NOT NULL CHECK (valor_total >= 0),
    valor_financiado NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (valor_financiado >= 0),
    valor_fgts NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (valor_fgts >= 0),
    percentual_obra NUMERIC(5,2) NOT NULL DEFAULT 0 CHECK (percentual_obra BETWEEN 0 AND 100),
    taxa_juros_obra_mensal NUMERIC(6,4) CHECK (taxa_juros_obra_mensal >= 0),
    possui_taxa_entrega BOOLEAN NOT NULL DEFAULT FALSE,
    valor_taxa_entrega NUMERIC(14,2) CHECK (valor_taxa_entrega >= 0),
    data_taxa_entrega DATE,
    observacoes VARCHAR(1000),
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE regra_pagamento (
    id BIGSERIAL PRIMARY KEY,
    imovel_id BIGINT NOT NULL REFERENCES imovel (id) ON DELETE CASCADE,
    credor_id BIGINT NOT NULL REFERENCES credor (id),
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('ATO', 'MENSAL', 'ANUAL', 'INCC')),
    valor NUMERIC(14,2) CHECK (valor >= 0),
    data_inicio DATE NOT NULL,
    data_fim DATE,
    CHECK (data_fim IS NULL OR data_fim >= data_inicio),
    CHECK (tipo = 'INCC' OR valor IS NOT NULL)
);

CREATE INDEX idx_regra_pagamento_imovel ON regra_pagamento (imovel_id);