-- Resumo contratual do imóvel (totais informados na tela de cadastro).
-- O detalhe por credor continua em regra_pagamento e deve conferir com estes totais.
ALTER TABLE imovel
    ADD COLUMN valor_ato NUMERIC(14,2) CHECK (valor_ato >= 0),
    ADD COLUMN data_ato DATE,
    ADD COLUMN valor_mensal NUMERIC(14,2) CHECK (valor_mensal >= 0),
    ADD COLUMN mensais_ate DATE,
    ADD COLUMN possui_anuais BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN valor_anual NUMERIC(14,2) CHECK (valor_anual >= 0),
    ADD COLUMN mes_anual INTEGER CHECK (mes_anual BETWEEN 1 AND 12),
    ADD COLUMN cobra_evolucao_obra BOOLEAN NOT NULL DEFAULT FALSE;