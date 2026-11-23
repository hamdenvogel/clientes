-- Alinha meusservicos.produto aos campos do Sistema de Vendas.
-- Execute em ambientes que ainda possuem marca/modelo/ano_*.

ALTER TABLE meusservicos.produto
    ALTER COLUMN descricao TYPE character varying(255);

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS categoria character varying(50),
    ADD COLUMN IF NOT EXISTS tamanho character varying(10),
    ADD COLUMN IF NOT EXISTS sabor character varying(100),
    ADD COLUMN IF NOT EXISTS estoque integer DEFAULT 0;

ALTER TABLE meusservicos.produto
    ALTER COLUMN preco_unitario TYPE numeric(19,2),
    ALTER COLUMN preco_unitario SET NOT NULL;

ALTER TABLE meusservicos.produto
    DROP COLUMN IF EXISTS marca,
    DROP COLUMN IF EXISTS modelo,
    DROP COLUMN IF EXISTS ano_fabricacao,
    DROP COLUMN IF EXISTS "anoFabricacao",
    DROP COLUMN IF EXISTS ano_modelo,
    DROP COLUMN IF EXISTS "anoModelo";

UPDATE meusservicos.produto SET estoque = 0 WHERE estoque IS NULL;
