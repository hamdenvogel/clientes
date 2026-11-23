-- Status de disponibilidade do produto + data/hora de estreia.
-- Execute no schema meusservicos (ddl-auto=none).

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'DISPONIVEL';

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS data_estreia TIMESTAMP NULL;

ALTER TABLE meusservicos.produto
    DROP CONSTRAINT IF EXISTS ck_produto_status;

ALTER TABLE meusservicos.produto
    ADD CONSTRAINT ck_produto_status CHECK (
        status IN ('DISPONIVEL', 'ESGOTADO', 'INDISPONIVEL', 'DESCONTINUADO', 'ESTREIA')
    );

CREATE INDEX IF NOT EXISTS idx_produto_status ON meusservicos.produto (status);
