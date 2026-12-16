-- Natalinos: código de referência, detalhes (ingredientes/kit) e serve_pessoas.
-- Schema meusservicos (ddl-auto=none). Execute no PostgreSQL.

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS codigo_referencia VARCHAR(20) NULL;

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS detalhes VARCHAR(1000) NULL;

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS serve_pessoas INTEGER NULL;

CREATE INDEX IF NOT EXISTS idx_produto_codigo_referencia
    ON meusservicos.produto (codigo_referencia)
    WHERE codigo_referencia IS NOT NULL;
