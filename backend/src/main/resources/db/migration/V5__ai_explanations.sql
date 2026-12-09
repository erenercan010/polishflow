-- AI-written extra explanations for catalog items. The catalog is shared, so
-- one explanation per item serves every user: it is generated once and then
-- read from here, which keeps cost and waiting time down.
CREATE TABLE ai_explanations (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    catalog_item_id BIGINT       NOT NULL REFERENCES catalog_items (id) ON DELETE CASCADE,
    -- JSON: {"grammarNote": ..., "examples": [{"polish": ..., "turkish": ...}], "memoryTip": ...}
    content         TEXT         NOT NULL,
    model           VARCHAR(100) NOT NULL,
    -- Who caused the generation; used for the per-user daily limit.
    requested_by    BIGINT       REFERENCES users (id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT uq_ai_explanations_item UNIQUE (catalog_item_id)
);

CREATE INDEX ix_ai_explanations_requested_by ON ai_explanations (requested_by, created_at);
