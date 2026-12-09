-- Generated pronunciation audio. Each (voice, speed, text) is synthesized once
-- and then served from here: it saves cost and plays instantly the next time.
-- Nothing else in the schema changes.
CREATE TABLE tts_audio (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- SHA-256 of voice + style + text: a fixed-size unique key for any text length.
    cache_key     CHAR(64)     NOT NULL,
    voice         VARCHAR(100) NOT NULL,
    style         VARCHAR(20)  NOT NULL,
    text          VARCHAR(300) NOT NULL,
    audio         BYTEA        NOT NULL,
    -- Who caused the generation; used for the per-user daily limit.
    requested_by  BIGINT       REFERENCES users (id) ON DELETE SET NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT uq_tts_audio_key UNIQUE (cache_key),
    CONSTRAINT ck_tts_audio_style CHECK (style IN ('WORD_NORMAL', 'WORD_SLOW', 'SENTENCE_NORMAL', 'SENTENCE_SLOW'))
);

CREATE INDEX ix_tts_audio_requested_by ON tts_audio (requested_by, created_at);
