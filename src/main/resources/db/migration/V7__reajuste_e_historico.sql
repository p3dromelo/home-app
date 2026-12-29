-- A parcela passa a lembrar a data com que foi gerada: assim o vencimento pode ser alterado
-- sem que o gerador crie a mesma parcela de novo.
ALTER TABLE lancamento ADD COLUMN data_original DATE;
UPDATE lancamento SET data_original = data_vencimento;
ALTER TABLE lancamento ALTER COLUMN data_original SET NOT NULL;

DROP INDEX uq_lancamento_regra_vencimento;
CREATE UNIQUE INDEX uq_lancamento_regra_original
    ON lancamento (regra_id, data_original)
    WHERE regra_id IS NOT NULL;

-- Histórico de alterações de valor e vencimento.
CREATE TABLE lancamento_alteracao (
    id BIGSERIAL PRIMARY KEY,
    lancamento_id BIGINT NOT NULL REFERENCES lancamento (id) ON DELETE CASCADE,
    valor_anterior NUMERIC(14,2) NOT NULL,
    valor_novo NUMERIC(14,2) NOT NULL,
    vencimento_anterior DATE NOT NULL,
    vencimento_novo DATE NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    usuario VARCHAR(150) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_alteracao_lancamento ON lancamento_alteracao (lancamento_id);