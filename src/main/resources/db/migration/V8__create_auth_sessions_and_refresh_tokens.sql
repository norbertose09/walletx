CREATE TABLE auth_sessions (
                               id UUID PRIMARY KEY,
                               user_id UUID NOT NULL REFERENCES users(id),
                               created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               expires_at TIMESTAMPTZ NOT NULL,
                               last_used_at TIMESTAMPTZ,
                               revoked_at TIMESTAMPTZ
);

CREATE INDEX idx_auth_sessions_user_id
    ON auth_sessions(user_id);

CREATE INDEX idx_auth_sessions_active
    ON auth_sessions(user_id, expires_at)
    WHERE revoked_at IS NULL;


CREATE TABLE refresh_tokens (
                                id UUID PRIMARY KEY,
                                session_id UUID NOT NULL REFERENCES auth_sessions(id),
                                token_hash VARCHAR(64) NOT NULL UNIQUE,
                                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                expires_at TIMESTAMPTZ NOT NULL,
                                used_at TIMESTAMPTZ,
                                revoked_at TIMESTAMPTZ,
                                replaced_by UUID REFERENCES refresh_tokens(id)
);

CREATE INDEX idx_refresh_tokens_session_id
    ON refresh_tokens(session_id);