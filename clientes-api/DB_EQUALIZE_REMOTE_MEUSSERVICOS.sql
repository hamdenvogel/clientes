-- Equaliza schema remoto meusservicos com o local (dev).
-- Idempotente. NÃO inclui migração de dados legado imagem->foto_perfil.
-- PostgreSQL 15+

BEGIN;

-- 1) Usuario: campos adicionais
ALTER TABLE meusservicos.usuario
    ADD COLUMN IF NOT EXISTS cpf VARCHAR(14),
    ADD COLUMN IF NOT EXISTS telefone VARCHAR(20),
    ADD COLUMN IF NOT EXISTS endereco VARCHAR(250),
    ADD COLUMN IF NOT EXISTS cidade VARCHAR(100),
    ADD COLUMN IF NOT EXISTS uf VARCHAR(2),
    ADD COLUMN IF NOT EXISTS cep VARCHAR(8),
    ADD COLUMN IF NOT EXISTS ativo BOOLEAN NOT NULL DEFAULT TRUE;

UPDATE meusservicos.usuario
SET cpf = 'USR' || LPAD(id::text, 11, '0')
WHERE cpf IS NULL OR BTRIM(cpf) = '';

ALTER TABLE meusservicos.usuario
    ALTER COLUMN cpf SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_usuario_cpf'
          AND conrelid = 'meusservicos.usuario'::regclass
    ) THEN
        ALTER TABLE meusservicos.usuario
            ADD CONSTRAINT uk_usuario_cpf UNIQUE (cpf);
    END IF;
END
$$;

-- 2) Usuario: confirmacao de e-mail
ALTER TABLE meusservicos.usuario
  ADD COLUMN IF NOT EXISTS email_confirmado boolean;

ALTER TABLE meusservicos.usuario
  ADD COLUMN IF NOT EXISTS email_confirmado_em timestamp;

ALTER TABLE meusservicos.usuario
  ALTER COLUMN email_confirmado SET DEFAULT false;

UPDATE meusservicos.usuario
SET email_confirmado = true,
    email_confirmado_em = COALESCE(email_confirmado_em, NOW())
WHERE email_confirmado IS NULL;

UPDATE meusservicos.usuario
SET email_confirmado = true,
    email_confirmado_em = COALESCE(email_confirmado_em, NOW())
WHERE email_confirmado = false
  AND email_confirmado_em IS NULL;

ALTER TABLE meusservicos.usuario
  ALTER COLUMN email_confirmado SET NOT NULL;

-- 3) registration_token
CREATE TABLE IF NOT EXISTS meusservicos.registration_token (
  id bigserial NOT NULL,
  usuario_id int8 NOT NULL,
  token_hash varchar(128) NOT NULL,
  purpose varchar(40) NOT NULL,
  expires_at timestamp NOT NULL,
  used_at timestamp NULL,
  created_at timestamp NOT NULL,
  CONSTRAINT registration_token_pkey PRIMARY KEY (id)
);

DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM pg_constraint c
    JOIN pg_namespace n ON n.oid = c.connamespace
    WHERE c.conname = 'fk_registration_token_usuario'
      AND n.nspname = 'meusservicos'
  ) THEN
    ALTER TABLE meusservicos.registration_token
      ADD CONSTRAINT fk_registration_token_usuario
      FOREIGN KEY (usuario_id) REFERENCES meusservicos.usuario(id);
  END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_registration_token_lookup_open
  ON meusservicos.registration_token (token_hash, purpose)
  WHERE used_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_registration_token_user_open
  ON meusservicos.registration_token (usuario_id, purpose)
  WHERE used_at IS NULL;

-- 4) foto_perfil (estrutura alinhada ao local; sem migrar legado)
CREATE TABLE IF NOT EXISTS meusservicos.foto_perfil (
    id                  bigserial PRIMARY KEY,
    owner_type          varchar(20) NOT NULL,
    owner_id            bigint NOT NULL,
    storage_provider    varchar(30) NOT NULL,
    object_key          varchar(500) NOT NULL,
    file_name_original  varchar(255),
    mime_type           varchar(100) NOT NULL,
    data                bytea,
    size_bytes          bigint NOT NULL,
    sha256              varchar(64),
    largura             integer,
    altura              integer,
    ativa               boolean NOT NULL DEFAULT true,
    created_at          timestamp without time zone NOT NULL DEFAULT now(),
    updated_at          timestamp without time zone NOT NULL DEFAULT now(),
    created_by          varchar(120),
    updated_by          varchar(120),
    CONSTRAINT ck_foto_perfil_size_positive CHECK (size_bytes > 0),
    CONSTRAINT ck_foto_perfil_owner_type CHECK (owner_type IN ('CLIENTE', 'PRESTADOR')),
    CONSTRAINT ck_foto_perfil_storage_provider CHECK (storage_provider IN ('S3', 'AZURE_BLOB', 'MINIO', 'DB')),
    CONSTRAINT ck_foto_perfil_mime CHECK (mime_type IN ('image/jpeg', 'image/png', 'image/webp'))
);

ALTER TABLE meusservicos.foto_perfil
    ADD COLUMN IF NOT EXISTS data bytea;

CREATE UNIQUE INDEX IF NOT EXISTS ux_foto_perfil_object_key
    ON meusservicos.foto_perfil (object_key);

CREATE UNIQUE INDEX IF NOT EXISTS ux_foto_perfil_owner_ativa
    ON meusservicos.foto_perfil (owner_type, owner_id)
    WHERE ativa = true;

CREATE INDEX IF NOT EXISTS ix_foto_perfil_owner
    ON meusservicos.foto_perfil (owner_type, owner_id);

CREATE INDEX IF NOT EXISTS ix_foto_perfil_owner_ativa
    ON meusservicos.foto_perfil (owner_type, owner_id, ativa);

CREATE INDEX IF NOT EXISTS ix_foto_perfil_created_at
    ON meusservicos.foto_perfil (created_at);

CREATE OR REPLACE FUNCTION meusservicos.fn_set_updated_at_foto_perfil()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.updated_at := now();
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_set_updated_at_foto_perfil ON meusservicos.foto_perfil;

CREATE TRIGGER trg_set_updated_at_foto_perfil
BEFORE UPDATE ON meusservicos.foto_perfil
FOR EACH ROW
EXECUTE FUNCTION meusservicos.fn_set_updated_at_foto_perfil();

COMMIT;
