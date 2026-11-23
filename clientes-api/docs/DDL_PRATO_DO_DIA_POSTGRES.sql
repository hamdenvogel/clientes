-- Prato do dia da padaria (um destaque por dia da semana, com desconto).
-- dia_semana: 1=Segunda ... 7=Domingo (ISO-8601)

CREATE TABLE IF NOT EXISTS meusservicos.prato_do_dia (
    id              SERIAL PRIMARY KEY,
    dia_semana      SMALLINT NOT NULL,
    titulo          VARCHAR(120) NOT NULL,
    descricao       VARCHAR(255),
    produto_id      INTEGER NOT NULL,
    desconto_percentual NUMERIC(5,2) NOT NULL DEFAULT 0,
    ativo           BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_prato_do_dia_dia_semana UNIQUE (dia_semana),
    CONSTRAINT ck_prato_do_dia_dia_semana CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT ck_prato_do_dia_desconto CHECK (desconto_percentual >= 0 AND desconto_percentual <= 100),
    CONSTRAINT fk_prato_do_dia_produto FOREIGN KEY (produto_id)
        REFERENCES meusservicos.produto (id)
);

CREATE INDEX IF NOT EXISTS idx_prato_do_dia_ativo ON meusservicos.prato_do_dia (ativo);
