-- Khóa idempotency cho các API POST tạo tài nguyên (header `Idempotency-Key`).
-- Client gửi lại cùng khóa (mạng chập chờn, bấm đúp, retry) → server trả lại kết quả cũ, không tạo bản ghi mới.
CREATE TABLE IF NOT EXISTS idempotency_keys (
    id            UUID PRIMARY KEY,
    user_id       UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    scope         VARCHAR(60)  NOT NULL,
    idem_key      VARCHAR(100) NOT NULL,
    request_hash  VARCHAR(64)  NOT NULL,
    status        VARCHAR(20)  NOT NULL CHECK (status IN ('IN_PROGRESS', 'COMPLETED')),
    resource_id   UUID,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    expires_at    TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_idempotency_keys_user_scope_key UNIQUE (user_id, scope, idem_key)
);

CREATE INDEX IF NOT EXISTS idx_idempotency_keys_expires_at ON idempotency_keys (expires_at);
