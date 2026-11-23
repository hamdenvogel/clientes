-- Equaliza PRODUCAO (DBaaS) com o schema local da padaria.
-- Adaptado a PKs bigint de produto/cliente no remoto.
-- Idempotente. Nao inclui dados (seed separado).
-- PostgreSQL 15+

BEGIN;

ALTER TABLE meusservicos.produto
    ALTER COLUMN descricao TYPE character varying(255);

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS categoria character varying(50),
    ADD COLUMN IF NOT EXISTS tamanho character varying(10),
    ADD COLUMN IF NOT EXISTS sabor character varying(100),
    ADD COLUMN IF NOT EXISTS estoque integer DEFAULT 0;

ALTER TABLE meusservicos.produto
    ALTER COLUMN preco_unitario TYPE numeric(19,2);

UPDATE meusservicos.produto SET preco_unitario = 0 WHERE preco_unitario IS NULL;
ALTER TABLE meusservicos.produto
    ALTER COLUMN preco_unitario SET NOT NULL;

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS lancamento boolean NOT NULL DEFAULT false;
UPDATE meusservicos.produto SET lancamento = false WHERE lancamento IS NULL;

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'DISPONIVEL';
ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS data_estreia TIMESTAMP NULL;
ALTER TABLE meusservicos.produto DROP CONSTRAINT IF EXISTS ck_produto_status;
ALTER TABLE meusservicos.produto
    ADD CONSTRAINT ck_produto_status CHECK (
        status IN ('DISPONIVEL', 'ESGOTADO', 'INDISPONIVEL', 'DESCONTINUADO', 'ESTREIA')
    );
CREATE INDEX IF NOT EXISTS idx_produto_status ON meusservicos.produto (status);

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS favorito BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS gourmet BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS sobremesa_especial BOOLEAN NOT NULL DEFAULT FALSE;
CREATE INDEX IF NOT EXISTS idx_produto_favorito ON meusservicos.produto (favorito);
CREATE INDEX IF NOT EXISTS idx_produto_gourmet ON meusservicos.produto (gourmet);
CREATE INDEX IF NOT EXISTS idx_produto_sobremesa_especial ON meusservicos.produto (sobremesa_especial);

ALTER TABLE meusservicos.produto
    DROP COLUMN IF EXISTS marca,
    DROP COLUMN IF EXISTS modelo,
    DROP COLUMN IF EXISTS ano_fabricacao,
    DROP COLUMN IF EXISTS "anoFabricacao",
    DROP COLUMN IF EXISTS ano_modelo,
    DROP COLUMN IF EXISTS "anoModelo";

UPDATE meusservicos.produto SET estoque = 0 WHERE estoque IS NULL;

ALTER TABLE meusservicos.cliente
    ADD COLUMN IF NOT EXISTS usuario_id BIGINT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS uk_cliente_usuario
    ON meusservicos.cliente (usuario_id)
    WHERE usuario_id IS NOT NULL;

CREATE TABLE IF NOT EXISTS meusservicos.produto_imagem (
    id              bigserial PRIMARY KEY,
    produto_id      bigint NOT NULL REFERENCES meusservicos.produto (id) ON DELETE CASCADE,
    file_name       character varying(255) NOT NULL,
    mime_type       character varying(100) NOT NULL,
    size_bytes      bigint NOT NULL,
    ordem           integer NOT NULL DEFAULT 0,
    principal       boolean NOT NULL DEFAULT false,
    data            bytea NOT NULL,
    created_at      timestamp without time zone NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_produto_imagem_produto
    ON meusservicos.produto_imagem (produto_id);
CREATE INDEX IF NOT EXISTS idx_produto_imagem_produto_ordem
    ON meusservicos.produto_imagem (produto_id, ordem);
CREATE UNIQUE INDEX IF NOT EXISTS uq_produto_imagem_principal
    ON meusservicos.produto_imagem (produto_id)
    WHERE principal = true;

CREATE TABLE IF NOT EXISTS meusservicos.prato_do_dia (
    id              SERIAL PRIMARY KEY,
    dia_semana      SMALLINT NOT NULL,
    titulo          VARCHAR(120) NOT NULL,
    descricao       VARCHAR(255),
    produto_id      BIGINT NOT NULL,
    desconto_percentual NUMERIC(5,2) NOT NULL DEFAULT 0,
    ativo           BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_prato_do_dia_dia_semana UNIQUE (dia_semana),
    CONSTRAINT ck_prato_do_dia_dia_semana CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT ck_prato_do_dia_desconto CHECK (desconto_percentual >= 0 AND desconto_percentual <= 100),
    CONSTRAINT fk_prato_do_dia_produto FOREIGN KEY (produto_id)
        REFERENCES meusservicos.produto (id)
);
CREATE INDEX IF NOT EXISTS idx_prato_do_dia_ativo ON meusservicos.prato_do_dia (ativo);

CREATE TABLE IF NOT EXISTS meusservicos.destaque_do_dia (
    id              SERIAL PRIMARY KEY,
    data_destaque   DATE NOT NULL,
    ordem           SMALLINT NOT NULL DEFAULT 1,
    titulo          VARCHAR(120) NOT NULL,
    descricao       VARCHAR(255),
    produto_id      BIGINT NOT NULL,
    ativo           BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_destaque_do_dia_data_ordem UNIQUE (data_destaque, ordem),
    CONSTRAINT ck_destaque_do_dia_ordem CHECK (ordem BETWEEN 1 AND 3),
    CONSTRAINT fk_destaque_do_dia_produto FOREIGN KEY (produto_id)
        REFERENCES meusservicos.produto (id)
);
CREATE INDEX IF NOT EXISTS idx_destaque_do_dia_data ON meusservicos.destaque_do_dia (data_destaque);
CREATE INDEX IF NOT EXISTS idx_destaque_do_dia_ativo ON meusservicos.destaque_do_dia (ativo);

CREATE TABLE IF NOT EXISTS meusservicos.encomenda (
    id                  SERIAL PRIMARY KEY,
    cliente_id          BIGINT NOT NULL,
    data_encomenda      TIMESTAMP NOT NULL DEFAULT NOW(),
    data_retirada       TIMESTAMP NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'ABERTA',
    observacao          VARCHAR(500),
    total               NUMERIC(12,2) NOT NULL DEFAULT 0,
    CONSTRAINT ck_encomenda_status CHECK (
        status IN ('ABERTA', 'CONFIRMADA', 'EM_PRODUCAO', 'PRONTA', 'ENTREGUE', 'FECHADA', 'CANCELADA')
    ),
    CONSTRAINT fk_encomenda_cliente FOREIGN KEY (cliente_id)
        REFERENCES meusservicos.cliente (id)
);
CREATE INDEX IF NOT EXISTS idx_encomenda_cliente ON meusservicos.encomenda (cliente_id);
CREATE INDEX IF NOT EXISTS idx_encomenda_status ON meusservicos.encomenda (status);
CREATE INDEX IF NOT EXISTS idx_encomenda_data_retirada ON meusservicos.encomenda (data_retirada);

ALTER TABLE meusservicos.encomenda DROP CONSTRAINT IF EXISTS ck_encomenda_status;
ALTER TABLE meusservicos.encomenda
    ADD CONSTRAINT ck_encomenda_status CHECK (
        status IN ('ABERTA', 'CONFIRMADA', 'EM_PRODUCAO', 'PRONTA', 'ENTREGUE', 'FECHADA', 'CANCELADA')
    );

CREATE TABLE IF NOT EXISTS meusservicos.item_encomenda (
    id              SERIAL PRIMARY KEY,
    encomenda_id    INTEGER NOT NULL,
    produto_id      BIGINT NOT NULL,
    quantidade      INTEGER NOT NULL,
    preco_unitario  NUMERIC(12,2) NOT NULL,
    CONSTRAINT ck_item_encomenda_qtd CHECK (quantidade > 0),
    CONSTRAINT fk_item_encomenda_encomenda FOREIGN KEY (encomenda_id)
        REFERENCES meusservicos.encomenda (id) ON DELETE CASCADE,
    CONSTRAINT fk_item_encomenda_produto FOREIGN KEY (produto_id)
        REFERENCES meusservicos.produto (id)
);
CREATE INDEX IF NOT EXISTS idx_item_encomenda_encomenda ON meusservicos.item_encomenda (encomenda_id);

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
CREATE INDEX IF NOT EXISTS idx_encomenda_brinde_encomenda ON meusservicos.encomenda_brinde (encomenda_id);
CREATE INDEX IF NOT EXISTS idx_encomenda_brinde_brinde ON meusservicos.encomenda_brinde (brinde_id);

CREATE TABLE IF NOT EXISTS meusservicos.cobranca (
    id                  SERIAL PRIMARY KEY,
    encomenda_id        INTEGER NOT NULL,
    cliente_id          BIGINT NOT NULL,
    valor               NUMERIC(12,2) NOT NULL,
    valor_itens         NUMERIC(12,2),
    valor_frete         NUMERIC(12,2) NOT NULL DEFAULT 0,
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

ALTER TABLE meusservicos.cobranca ADD COLUMN IF NOT EXISTS valor_itens NUMERIC(12,2);
ALTER TABLE meusservicos.cobranca ADD COLUMN IF NOT EXISTS valor_frete NUMERIC(12,2) NOT NULL DEFAULT 0;
UPDATE meusservicos.cobranca SET valor_itens = valor WHERE valor_itens IS NULL;

CREATE TABLE IF NOT EXISTS meusservicos.entrega (
    id                      SERIAL PRIMARY KEY,
    encomenda_id            INTEGER NOT NULL,
    cliente_id              BIGINT NOT NULL,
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
    CONSTRAINT ck_entrega_tipo CHECK (tipo IN ('RETIRADA_LOJA', 'ENTREGA_ENDERECO')),
    CONSTRAINT ck_entrega_status CHECK (
        status IN (
            'AGUARDANDO_RETIRADA', 'RETIRADA', 'AGUARDANDO_PARCEIRO',
            'A_CAMINHO_LOJA', 'NO_LOCAL', 'A_CAMINHO_CLIENTE', 'ENTREGUE', 'CANCELADA'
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

COMMIT;
