ALTER TABLE refresh_tokens ADD expires_at TIMESTAMP NOT NULL;

ALTER TABLE refresh_tokens ADD issued_at TIMESTAMP NOT NULL;