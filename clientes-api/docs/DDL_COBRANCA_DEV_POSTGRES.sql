-- Cobrança (boleto + PIX QR) ligada à encomenda.
-- Schema meusservicos (ddl-auto=none). Execute no PostgreSQL.
-- Modo desenvolvimento (local ou Cloud).

-- 1) Status FECHADA na encomenda
ALTER TABLE meusservicos.encomenda
    DROP CONSTRAINT IF EXISTS ck_encomenda_status;

ALTER TABLE meusservicos.encomenda
    ADD CONSTRAINT ck_encomenda_status CHECK (
        status IN (
            'ABERTA',
            'CONFIRMADA',
            'EM_PRODUCAO',
            'PRONTA',
            'ENTREGUE',
            'FECHADA',
            'CANCELADA'
        )
    );

-- 2) Tabela de cobrança DEV
CREATE TABLE IF NOT EXISTS meusservicos.cobranca (
    id                  SERIAL PRIMARY KEY,
    encomenda_id        INTEGER NOT NULL,
    cliente_id          INTEGER NOT NULL,
    valor               NUMERIC(12,2) NOT NULL,
    vencimento          DATE NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    linha_digitavel     VARCHAR(60),
    codigo_barras       VARCHAR(50),
    pix_payload         VARCHAR(512),
    pix_tx_id           VARCHAR(40),
    meio_pagamento      VARCHAR(20),
    pago_em             TIMESTAMP NULL,
    criado_em           TIMESTAMP NOT NULL DEFAULT NOW(),
    observacao          VARCHAR(255),
    CONSTRAINT ck_cobranca_status CHECK (status IN ('PENDENTE', 'PAGA', 'CANCELADA')),
    CONSTRAINT ck_cobranca_meio CHECK (
        meio_pagamento IS NULL OR meio_pagamento IN ('BOLETO', 'PIX')
    ),
    CONSTRAINT uk_cobranca_encomenda UNIQUE (encomenda_id),
    CONSTRAINT fk_cobranca_encomenda FOREIGN KEY (encomenda_id)
        REFERENCES meusservicos.encomenda (id) ON DELETE CASCADE,
    CONSTRAINT fk_cobranca_cliente FOREIGN KEY (cliente_id)
        REFERENCES meusservicos.cliente (id)
);

CREATE INDEX IF NOT EXISTS idx_cobranca_cliente ON meusservicos.cobranca (cliente_id);
CREATE INDEX IF NOT EXISTS idx_cobranca_status ON meusservicos.cobranca (status);
CREATE INDEX IF NOT EXISTS idx_cobranca_vencimento ON meusservicos.cobranca (vencimento);
