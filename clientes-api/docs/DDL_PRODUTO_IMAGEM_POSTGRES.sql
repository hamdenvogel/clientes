-- Galeria de imagens para produtos da padaria (várias fotos por produto).

CREATE TABLE IF NOT EXISTS meusservicos.produto_imagem (
    id              bigserial PRIMARY KEY,
    produto_id      integer NOT NULL REFERENCES meusservicos.produto (id) ON DELETE CASCADE,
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

-- Garante no máximo uma imagem principal por produto
CREATE UNIQUE INDEX IF NOT EXISTS uq_produto_imagem_principal
    ON meusservicos.produto_imagem (produto_id)
    WHERE principal = true;
