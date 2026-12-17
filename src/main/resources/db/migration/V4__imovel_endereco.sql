-- Endereço do imóvel (preenchido a partir do CEP, mas editável).
ALTER TABLE imovel
    ADD COLUMN cep VARCHAR(8) CHECK (cep IS NULL OR cep ~ '^[0-9]{8}$'),
    ADD COLUMN logradouro VARCHAR(150),
    ADD COLUMN numero_endereco VARCHAR(20),
    ADD COLUMN complemento VARCHAR(100),
    ADD COLUMN bairro VARCHAR(100),
    ADD COLUMN cidade VARCHAR(100),
    ADD COLUMN uf VARCHAR(2) CHECK (uf IS NULL OR uf ~ '^[A-Z]{2}$');