CREATE TABLE idempotency_keys (
    chave              VARCHAR(255)       PRIMARY KEY,
    hash_requisicao    CHAR(64)           NOT NULL,
    lancamento_id      UUID               NOT NULL REFERENCES lancamentos (id),
    criado_em          TIMESTAMPTZ        NOT NULL
);

CREATE INDEX idx_idempotency_keys_criado_em ON idempotency_keys (criado_em)