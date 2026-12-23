-- Contas a pagar: uma linha por parcela gerada a partir das regras de pagamento.
CREATE TABLE lancamento (
    id BIGSERIAL PRIMARY KEY,
    imovel_id BIGINT NOT NULL REFERENCES imovel (id) ON DELETE CASCADE,
    regra_id BIGINT REFERENCES regra_pagamento (id) ON DELETE SET NULL,
    credor_id BIGINT NOT NULL REFERENCES credor (id),
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('ATO', 'MENSAL', 'ANUAL')),
    competencia DATE NOT NULL,
    data_vencimento DATE NOT NULL,
    valor_previsto NUMERIC(14,2) NOT NULL CHECK (valor_previsto >= 0),
    pago BOOLEAN NOT NULL DEFAULT FALSE,
    data_pagamento DATE,
    valor_pago NUMERIC(14,2) CHECK (valor_pago >= 0),
    observacao VARCHAR(500),
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (pago OR (data_pagamento IS NULL AND valor_pago IS NULL))
);

-- Impede gerar duas vezes a mesma parcela da mesma regra.
CREATE UNIQUE INDEX uq_lancamento_regra_vencimento
    ON lancamento (regra_id, data_vencimento)
    WHERE regra_id IS NOT NULL;

CREATE INDEX idx_lancamento_imovel_vencimento ON lancamento (imovel_id, data_vencimento);