-- Every table below belongs to a user. ON DELETE CASCADE means that deleting a
-- user (or a word) automatically deletes the rows that depend on it.

-- ---------------------------------------------------------------------------
-- vocabulary: the words a user is learning
-- ---------------------------------------------------------------------------
CREATE TABLE vocabulary (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id             BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    polish_word         VARCHAR(100) NOT NULL,
    turkish_translation VARCHAR(200) NOT NULL,
    english_translation VARCHAR(200),
    example_sentence    VARCHAR(500),
    example_translation VARCHAR(500),
    category            VARCHAR(20)  NOT NULL,
    difficulty          VARCHAR(20)  NOT NULL,
    notes               VARCHAR(1000),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),

    -- The allowed values mirror the Java enums WordCategory and Difficulty.
    CONSTRAINT ck_vocabulary_category CHECK (category IN
        ('NOUN', 'VERB', 'ADJECTIVE', 'ADVERB', 'PRONOUN', 'PREPOSITION',
         'CONJUNCTION', 'NUMERAL', 'PHRASE', 'OTHER')),
    CONSTRAINT ck_vocabulary_difficulty CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD'))
);

-- Duplicate protection: the same user cannot save the same word with the same
-- translation twice (ignoring upper/lower case). The same word with a different
-- meaning is still allowed, e.g. "zamek" = castle and "zamek" = lock.
-- This index also speeds up every "all words of user X" query, because user_id
-- is its first column.
CREATE UNIQUE INDEX uq_vocabulary_user_word_translation
    ON vocabulary (user_id, lower(polish_word), lower(turkish_translation));

-- ---------------------------------------------------------------------------
-- review_progress: SM-2 spaced repetition state, one row per word
-- ---------------------------------------------------------------------------
CREATE TABLE review_progress (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- No user_id column here: the owner is always the owner of the word.
    -- Storing it twice would allow the two values to disagree.
    vocabulary_id    BIGINT           NOT NULL REFERENCES vocabulary (id) ON DELETE CASCADE,
    repetition_count INTEGER          NOT NULL DEFAULT 0,
    easiness_factor  DOUBLE PRECISION NOT NULL DEFAULT 2.5,
    interval_days    INTEGER          NOT NULL DEFAULT 0,
    next_review_date DATE             NOT NULL DEFAULT CURRENT_DATE,
    status           VARCHAR(20)      NOT NULL DEFAULT 'NEW',
    last_reviewed_at TIMESTAMPTZ,
    updated_at       TIMESTAMPTZ      NOT NULL DEFAULT now(),

    CONSTRAINT uq_review_progress_vocabulary UNIQUE (vocabulary_id),
    CONSTRAINT ck_review_progress_status CHECK (status IN ('NEW', 'LEARNING', 'REVIEW', 'MASTERED')),
    CONSTRAINT ck_review_progress_easiness CHECK (easiness_factor >= 1.3),
    CONSTRAINT ck_review_progress_counts CHECK (repetition_count >= 0 AND interval_days >= 0)
);

-- "Which words are due today?" filters on next_review_date.
CREATE INDEX ix_review_progress_next_review_date ON review_progress (next_review_date);

-- ---------------------------------------------------------------------------
-- daily_goals: one row of settings per user
-- ---------------------------------------------------------------------------
CREATE TABLE daily_goals (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id              BIGINT  NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    daily_new_words_goal INTEGER NOT NULL DEFAULT 5,
    daily_reviews_goal   INTEGER NOT NULL DEFAULT 20,

    CONSTRAINT uq_daily_goals_user UNIQUE (user_id),
    CONSTRAINT ck_daily_goals_positive CHECK (daily_new_words_goal >= 0 AND daily_reviews_goal >= 0)
);

-- ---------------------------------------------------------------------------
-- daily_activity: one row per user per calendar day (used for streaks, charts)
-- ---------------------------------------------------------------------------
CREATE TABLE daily_activity (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id           BIGINT  NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    activity_date     DATE    NOT NULL,
    words_learned     INTEGER NOT NULL DEFAULT 0,
    words_reviewed    INTEGER NOT NULL DEFAULT 0,
    quizzes_completed INTEGER NOT NULL DEFAULT 0,

    -- Also serves as the index for "activity of user X between two dates".
    CONSTRAINT uq_daily_activity_user_date UNIQUE (user_id, activity_date)
);

-- ---------------------------------------------------------------------------
-- quiz_results: history of finished quizzes
-- ---------------------------------------------------------------------------
CREATE TABLE quiz_results (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id          BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    total_questions  INTEGER     NOT NULL,
    correct_answers  INTEGER     NOT NULL,
    duration_seconds INTEGER     NOT NULL,
    completed_at     TIMESTAMPTZ NOT NULL DEFAULT now(),

    -- No score column: the score is always correct_answers / total_questions,
    -- so it is calculated in Java instead of being stored a second time.
    CONSTRAINT ck_quiz_results_counts CHECK
        (total_questions > 0 AND correct_answers BETWEEN 0 AND total_questions AND duration_seconds >= 0)
);

CREATE INDEX ix_quiz_results_user_completed ON quiz_results (user_id, completed_at DESC);
