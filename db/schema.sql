CREATE TABLE IF NOT EXISTS condition_configs (
    id          BIGSERIAL PRIMARY KEY,
    type        VARCHAR(255) NOT NULL,
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    is_required BOOLEAN      NOT NULL DEFAULT FALSE,
    priority    INTEGER      NOT NULL DEFAULT 0,
    parameters  JSONB        NOT NULL DEFAULT '{}'::jsonb
);

CREATE TABLE IF NOT EXISTS scoring_results (
    id              BIGSERIAL PRIMARY KEY,
    is_approved     BOOLEAN     NOT NULL,
    eligible_amount NUMERIC,
    message         VARCHAR(1024),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS condition_evaluations (
    id                BIGSERIAL PRIMARY KEY,
    condition_name    VARCHAR(255),
    is_required       BOOLEAN NOT NULL,
    passed            BOOLEAN NOT NULL,
    eligible_amount   NUMERIC,
    message           VARCHAR(1024),
    parameters        JSONB   NOT NULL DEFAULT '{}'::jsonb,
    scoring_result_id BIGINT REFERENCES scoring_results (id)
);

CREATE INDEX IF NOT EXISTS idx_condition_evaluations_result
    ON condition_evaluations (scoring_result_id);

CREATE INDEX IF NOT EXISTS idx_condition_configs_enabled
    ON condition_configs (enabled);
