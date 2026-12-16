-- Equaliza PRODUCAO (DBaaS PostgreSQL 15) com as ultimas atualizacoes locais.
-- Banco: jdbc:postgresql://dbsyspostgres.postgresql.dbaas.com.br:5432/dbsyspostgres
-- Schema: meusservicos
--
-- Origem da diferenca (comparacao local x producao em 2026-12-16):
--   produto.codigo_referencia, produto.detalhes, produto.serve_pessoas
--   encomenda.desconto_valor, encomenda.desconto_tipo
--   item_encomenda.desconto_valor, item_encomenda.desconto_tipo
--
-- Idempotente. Nao inclui seed/dados.
-- Nao altera PKs/FKs bigint ja existentes em producao (cliente/produto).
-- PostgreSQL 15+

BEGIN;

-- 1) Produto: natalinos / referencia de flyer
ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS codigo_referencia VARCHAR(20) NULL;

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS detalhes VARCHAR(1000) NULL;

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS serve_pessoas INTEGER NULL;

CREATE INDEX IF NOT EXISTS idx_produto_codigo_referencia
    ON meusservicos.produto (codigo_referencia)
    WHERE codigo_referencia IS NOT NULL;

-- 2) Encomenda: desconto no carrinho
ALTER TABLE meusservicos.encomenda
    ADD COLUMN IF NOT EXISTS desconto_valor NUMERIC(12,2) NOT NULL DEFAULT 0;

ALTER TABLE meusservicos.encomenda
    ADD COLUMN IF NOT EXISTS desconto_tipo VARCHAR(12) NOT NULL DEFAULT 'VALOR';

UPDATE meusservicos.encomenda
SET desconto_valor = 0
WHERE desconto_valor IS NULL;

UPDATE meusservicos.encomenda
SET desconto_tipo = 'VALOR'
WHERE desconto_tipo IS NULL OR btrim(desconto_tipo) = '';

ALTER TABLE meusservicos.encomenda
    DROP CONSTRAINT IF EXISTS ck_encomenda_desconto_tipo;

ALTER TABLE meusservicos.encomenda
    ADD CONSTRAINT ck_encomenda_desconto_tipo
    CHECK (desconto_tipo IN ('VALOR', 'PERCENTUAL'));

ALTER TABLE meusservicos.encomenda
    DROP CONSTRAINT IF EXISTS ck_encomenda_desconto_valor;

ALTER TABLE meusservicos.encomenda
    ADD CONSTRAINT ck_encomenda_desconto_valor
    CHECK (desconto_valor >= 0);

-- 3) Item da encomenda: desconto por produto
ALTER TABLE meusservicos.item_encomenda
    ADD COLUMN IF NOT EXISTS desconto_valor NUMERIC(12,2) NOT NULL DEFAULT 0;

ALTER TABLE meusservicos.item_encomenda
    ADD COLUMN IF NOT EXISTS desconto_tipo VARCHAR(12) NOT NULL DEFAULT 'VALOR';

UPDATE meusservicos.item_encomenda
SET desconto_valor = 0
WHERE desconto_valor IS NULL;

UPDATE meusservicos.item_encomenda
SET desconto_tipo = 'VALOR'
WHERE desconto_tipo IS NULL OR btrim(desconto_tipo) = '';

ALTER TABLE meusservicos.item_encomenda
    DROP CONSTRAINT IF EXISTS ck_item_encomenda_desconto_tipo;

ALTER TABLE meusservicos.item_encomenda
    ADD CONSTRAINT ck_item_encomenda_desconto_tipo
    CHECK (desconto_tipo IN ('VALOR', 'PERCENTUAL'));

ALTER TABLE meusservicos.item_encomenda
    DROP CONSTRAINT IF EXISTS ck_item_encomenda_desconto_valor;

ALTER TABLE meusservicos.item_encomenda
    ADD CONSTRAINT ck_item_encomenda_desconto_valor
    CHECK (desconto_valor >= 0);

COMMIT;

-- Conferencia (somente leitura):
-- SELECT table_name, column_name, data_type, character_maximum_length,
--        numeric_precision, numeric_scale, is_nullable, column_default
-- FROM information_schema.columns
-- WHERE table_schema = 'meusservicos'
--   AND (
--        (table_name = 'produto' AND column_name IN ('codigo_referencia', 'detalhes', 'serve_pessoas'))
--     OR (table_name IN ('encomenda', 'item_encomenda') AND column_name IN ('desconto_valor', 'desconto_tipo'))
--   )
-- ORDER BY table_name, column_name;
