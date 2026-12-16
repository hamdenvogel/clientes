-- Desconto opcional na encomenda (carrinho) e por item de produto.
-- Idempotente para PostgreSQL.

ALTER TABLE meusservicos.encomenda
  ADD COLUMN IF NOT EXISTS desconto_valor NUMERIC(12,2) NOT NULL DEFAULT 0;

ALTER TABLE meusservicos.encomenda
  ADD COLUMN IF NOT EXISTS desconto_tipo VARCHAR(12) NOT NULL DEFAULT 'VALOR';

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

ALTER TABLE meusservicos.item_encomenda
  ADD COLUMN IF NOT EXISTS desconto_valor NUMERIC(12,2) NOT NULL DEFAULT 0;

ALTER TABLE meusservicos.item_encomenda
  ADD COLUMN IF NOT EXISTS desconto_tipo VARCHAR(12) NOT NULL DEFAULT 'VALOR';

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
