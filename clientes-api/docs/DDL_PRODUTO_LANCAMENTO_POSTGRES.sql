-- Marca produtos novos (lançamentos) vs cardápio já consolidado.
-- Execute em ambientes que ainda não possuem a coluna.

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS lancamento boolean NOT NULL DEFAULT false;

UPDATE meusservicos.produto
SET lancamento = false
WHERE lancamento IS NULL;
