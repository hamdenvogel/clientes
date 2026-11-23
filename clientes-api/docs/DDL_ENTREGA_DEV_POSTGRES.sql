-- Entrega (retirada na loja ou entrega no endereço via iFood).
-- Schema meusservicos (ddl-auto=none). Execute no PostgreSQL.
-- Modo desenvolvimento (local ou Cloud).

-- 1) Tabela entrega 1:1 com encomenda
CREATE TABLE IF NOT EXISTS meusservicos.entrega (
    id                      SERIAL PRIMARY KEY,
    encomenda_id            INTEGER NOT NULL,
    cliente_id              INTEGER NOT NULL,
    tipo                    VARCHAR(30) NOT NULL,
    status                  VARCHAR(40) NOT NULL,
    frete                   NUMERIC(12,2) NOT NULL DEFAULT 0,
    endereco_entrega        VARCHAR(300),
    parceiro_nome           VARCHAR(120),
    parceiro_veiculo        VARCHAR(80),
    loja_lat                NUMERIC(10,7),
    loja_lng                NUMERIC(10,7),
    destino_lat             NUMERIC(10,7),
    destino_lng             NUMERIC(10,7),
    atual_lat               NUMERIC(10,7),
    atual_lng               NUMERIC(10,7),
    progresso_rota          NUMERIC(5,2) NOT NULL DEFAULT 0,
    criado_em               TIMESTAMP NOT NULL DEFAULT NOW(),
    atualizado_em           TIMESTAMP NOT NULL DEFAULT NOW(),
    entregue_em             TIMESTAMP NULL,
    observacao              VARCHAR(255),
    CONSTRAINT ck_entrega_tipo CHECK (
        tipo IN ('RETIRADA_LOJA', 'ENTREGA_ENDERECO')
    ),
    CONSTRAINT ck_entrega_status CHECK (
        status IN (
            'AGUARDANDO_RETIRADA',
            'RETIRADA',
            'AGUARDANDO_PARCEIRO',
            'A_CAMINHO_LOJA',
            'NO_LOCAL',
            'A_CAMINHO_CLIENTE',
            'ENTREGUE',
            'CANCELADA'
        )
    ),
    CONSTRAINT uk_entrega_encomenda UNIQUE (encomenda_id),
    CONSTRAINT fk_entrega_encomenda FOREIGN KEY (encomenda_id)
        REFERENCES meusservicos.encomenda (id) ON DELETE CASCADE,
    CONSTRAINT fk_entrega_cliente FOREIGN KEY (cliente_id)
        REFERENCES meusservicos.cliente (id)
);

CREATE INDEX IF NOT EXISTS idx_entrega_cliente ON meusservicos.entrega (cliente_id);
CREATE INDEX IF NOT EXISTS idx_entrega_tipo ON meusservicos.entrega (tipo);
CREATE INDEX IF NOT EXISTS idx_entrega_status ON meusservicos.entrega (status);

-- 2) Discriminar itens + frete na cobrança
ALTER TABLE meusservicos.cobranca
    ADD COLUMN IF NOT EXISTS valor_itens NUMERIC(12,2);

ALTER TABLE meusservicos.cobranca
    ADD COLUMN IF NOT EXISTS valor_frete NUMERIC(12,2) NOT NULL DEFAULT 0;

UPDATE meusservicos.cobranca
SET valor_itens = valor
WHERE valor_itens IS NULL;
