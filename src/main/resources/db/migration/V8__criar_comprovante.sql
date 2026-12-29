CREATE TABLE comprovante (
    id BIGSERIAL PRIMARY KEY,
    lancamento_id BIGINT NOT NULL REFERENCES lancamento (id) ON DELETE CASCADE,
    nome_original VARCHAR(200) NOT NULL,
    nome_arquivo VARCHAR(60) NOT NULL UNIQUE,
    tipo_conteudo VARCHAR(50) NOT NULL,
    tamanho BIGINT NOT NULL CHECK (tamanho > 0),
    usuario VARCHAR(150) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_comprovante_lancamento ON comprovante (lancamento_id);