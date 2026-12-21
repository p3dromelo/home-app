-- O INCC deixa de ser uma regra fixa: passa a ser um pagamento variável (módulo próprio).
DELETE FROM regra_pagamento WHERE tipo = 'INCC';

DO $$
DECLARE
    c RECORD;
BEGIN
    FOR c IN
        SELECT conname
        FROM pg_constraint
        WHERE conrelid = 'regra_pagamento'::regclass
          AND contype = 'c'
          AND pg_get_constraintdef(oid) LIKE '%INCC%'
    LOOP
        EXECUTE format('ALTER TABLE regra_pagamento DROP CONSTRAINT %I', c.conname);
    END LOOP;
END $$;

ALTER TABLE regra_pagamento ALTER COLUMN valor SET NOT NULL;
ALTER TABLE regra_pagamento
    ADD CONSTRAINT regra_pagamento_tipo_check CHECK (tipo IN ('ATO', 'MENSAL', 'ANUAL'));