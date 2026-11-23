-- Brindes da padaria (grátis) + vínculo com encomenda.
-- schema: meusservicos | ddl-auto=none — executar manualmente no PostgreSQL.

CREATE TABLE IF NOT EXISTS meusservicos.brinde (
    id              SERIAL PRIMARY KEY,
    nome            VARCHAR(120) NOT NULL,
    descricao       VARCHAR(255),
    estoque         INTEGER NOT NULL DEFAULT 0,
    ativo           BOOLEAN NOT NULL DEFAULT TRUE,
    file_name       VARCHAR(255),
    mime_type       VARCHAR(100),
    size_bytes      BIGINT,
    data            BYTEA,
    criado_em       TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_brinde_estoque CHECK (estoque >= 0)
);

CREATE INDEX IF NOT EXISTS idx_brinde_ativo ON meusservicos.brinde (ativo);
CREATE INDEX IF NOT EXISTS idx_brinde_nome ON meusservicos.brinde (nome);

CREATE TABLE IF NOT EXISTS meusservicos.encomenda_brinde (
    id              SERIAL PRIMARY KEY,
    encomenda_id    INTEGER NOT NULL,
    brinde_id       INTEGER NOT NULL,
    quantidade      INTEGER NOT NULL,
    CONSTRAINT ck_encomenda_brinde_qtd CHECK (quantidade > 0),
    CONSTRAINT fk_encomenda_brinde_encomenda
        FOREIGN KEY (encomenda_id) REFERENCES meusservicos.encomenda (id) ON DELETE CASCADE,
    CONSTRAINT fk_encomenda_brinde_brinde
        FOREIGN KEY (brinde_id) REFERENCES meusservicos.brinde (id),
    CONSTRAINT uk_encomenda_brinde UNIQUE (encomenda_id, brinde_id)
);

CREATE INDEX IF NOT EXISTS idx_encomenda_brinde_encomenda
    ON meusservicos.encomenda_brinde (encomenda_id);

CREATE INDEX IF NOT EXISTS idx_encomenda_brinde_brinde
    ON meusservicos.encomenda_brinde (brinde_id);
