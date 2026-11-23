-- Padaria: tags de vitrine no produto, destaque do dia (por data) e encomendas.
-- Schema meusservicos (ddl-auto=none). Execute no PostgreSQL.

-- 1) Tags no produto (independentes de lançamento / prato do dia)
ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS favorito BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS gourmet BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE meusservicos.produto
    ADD COLUMN IF NOT EXISTS sobremesa_especial BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX IF NOT EXISTS idx_produto_favorito ON meusservicos.produto (favorito);
CREATE INDEX IF NOT EXISTS idx_produto_gourmet ON meusservicos.produto (gourmet);
CREATE INDEX IF NOT EXISTS idx_produto_sobremesa_especial ON meusservicos.produto (sobremesa_especial);

-- 2) Vínculo Cliente ↔ Usuário (para “minhas encomendas”)
ALTER TABLE meusservicos.cliente
    ADD COLUMN IF NOT EXISTS usuario_id BIGINT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uk_cliente_usuario
    ON meusservicos.cliente (usuario_id)
    WHERE usuario_id IS NOT NULL;

-- 3) Destaque do dia (até 3 itens por data civil — não confundir com prato_do_dia)
CREATE TABLE IF NOT EXISTS meusservicos.destaque_do_dia (
    id              SERIAL PRIMARY KEY,
    data_destaque   DATE NOT NULL,
    ordem           SMALLINT NOT NULL DEFAULT 1,
    titulo          VARCHAR(120) NOT NULL,
    descricao       VARCHAR(255),
    produto_id      INTEGER NOT NULL,
    ativo           BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_destaque_do_dia_data_ordem UNIQUE (data_destaque, ordem),
    CONSTRAINT ck_destaque_do_dia_ordem CHECK (ordem BETWEEN 1 AND 3),
    CONSTRAINT fk_destaque_do_dia_produto FOREIGN KEY (produto_id)
        REFERENCES meusservicos.produto (id)
);

CREATE INDEX IF NOT EXISTS idx_destaque_do_dia_data ON meusservicos.destaque_do_dia (data_destaque);
CREATE INDEX IF NOT EXISTS idx_destaque_do_dia_ativo ON meusservicos.destaque_do_dia (ativo);

-- 4) Encomendas da padaria
CREATE TABLE IF NOT EXISTS meusservicos.encomenda (
    id                  SERIAL PRIMARY KEY,
    cliente_id          INTEGER NOT NULL,
    data_encomenda      TIMESTAMP NOT NULL DEFAULT NOW(),
    data_retirada       TIMESTAMP NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'ABERTA',
    observacao          VARCHAR(500),
    total               NUMERIC(12,2) NOT NULL DEFAULT 0,
    CONSTRAINT ck_encomenda_status CHECK (
        status IN ('ABERTA', 'CONFIRMADA', 'EM_PRODUCAO', 'PRONTA', 'ENTREGUE', 'CANCELADA')
    ),
    CONSTRAINT fk_encomenda_cliente FOREIGN KEY (cliente_id)
        REFERENCES meusservicos.cliente (id)
);

CREATE INDEX IF NOT EXISTS idx_encomenda_cliente ON meusservicos.encomenda (cliente_id);
CREATE INDEX IF NOT EXISTS idx_encomenda_status ON meusservicos.encomenda (status);
CREATE INDEX IF NOT EXISTS idx_encomenda_data_retirada ON meusservicos.encomenda (data_retirada);

CREATE TABLE IF NOT EXISTS meusservicos.item_encomenda (
    id              SERIAL PRIMARY KEY,
    encomenda_id    INTEGER NOT NULL,
    produto_id      INTEGER NOT NULL,
    quantidade      INTEGER NOT NULL,
    preco_unitario  NUMERIC(12,2) NOT NULL,
    CONSTRAINT ck_item_encomenda_qtd CHECK (quantidade > 0),
    CONSTRAINT fk_item_encomenda_encomenda FOREIGN KEY (encomenda_id)
        REFERENCES meusservicos.encomenda (id) ON DELETE CASCADE,
    CONSTRAINT fk_item_encomenda_produto FOREIGN KEY (produto_id)
        REFERENCES meusservicos.produto (id)
);

CREATE INDEX IF NOT EXISTS idx_item_encomenda_encomenda ON meusservicos.item_encomenda (encomenda_id);
