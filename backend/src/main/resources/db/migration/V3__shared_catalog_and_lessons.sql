-- PolishFlow changes from a personal vocabulary notebook into a learning
-- platform. Content now belongs to the application and is shared by everyone;
-- only learning progress is personal.
--
--   shared content        topics, lessons, catalog_items
--   lesson assignment     user_lessons
--   personal progress     review_progress   (also holds the review schedule)
--   activity and quizzes  daily_goals, daily_activity, quiz_results (unchanged)

-- ---------------------------------------------------------------------------
-- Remove the notebook tables. Words typed in by users have no place in the
-- new model; accounts and everything else are kept.
-- ---------------------------------------------------------------------------
DROP TABLE review_progress;
DROP TABLE vocabulary;

-- ---------------------------------------------------------------------------
-- users: the level the user is studying. NULL = has not chosen yet (onboarding).
-- ---------------------------------------------------------------------------
ALTER TABLE users
    ADD COLUMN cefr_level VARCHAR(2),
    ADD CONSTRAINT ck_users_cefr_level CHECK (cefr_level IN ('A1', 'A2', 'B1', 'B2'));

-- ---------------------------------------------------------------------------
-- topics: real-life themes such as shopping or public transport
-- ---------------------------------------------------------------------------
CREATE TABLE topics (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- Stable name used by the content files, e.g. 'SHOPPING'.
    code       VARCHAR(50)  NOT NULL,
    name_tr    VARCHAR(100) NOT NULL,
    name_en    VARCHAR(100) NOT NULL,
    sort_order INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT uq_topics_code UNIQUE (code)
);

-- ---------------------------------------------------------------------------
-- lessons: one day's worth of content. Lessons of a level are studied in the
-- order of sequence_number.
-- ---------------------------------------------------------------------------
CREATE TABLE lessons (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code            VARCHAR(100) NOT NULL,
    cefr_level      VARCHAR(2)   NOT NULL,
    sequence_number INTEGER      NOT NULL,
    topic_id        BIGINT       NOT NULL REFERENCES topics (id),
    title_tr        VARCHAR(200) NOT NULL,

    CONSTRAINT uq_lessons_code UNIQUE (code),
    CONSTRAINT uq_lessons_level_sequence UNIQUE (cefr_level, sequence_number),
    CONSTRAINT ck_lessons_cefr_level CHECK (cefr_level IN ('A1', 'A2', 'B1', 'B2')),
    CONSTRAINT ck_lessons_sequence CHECK (sequence_number > 0)
);

-- ---------------------------------------------------------------------------
-- catalog_items: the words and expressions everyone learns from.
--
-- Every item is introduced by exactly one lesson, so it carries lesson_id
-- directly instead of going through a join table. That is also what
-- guarantees a user is never shown the same item as "new" twice. Level and
-- topic are not repeated here: they are those of the item's lesson.
-- ---------------------------------------------------------------------------
CREATE TABLE catalog_items (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                VARCHAR(100) NOT NULL,
    lesson_id           BIGINT       NOT NULL REFERENCES lessons (id),
    position            INTEGER      NOT NULL,
    item_type           VARCHAR(20)  NOT NULL,
    polish_text         VARCHAR(200) NOT NULL,
    turkish_translation VARCHAR(300) NOT NULL,
    english_translation VARCHAR(300),
    part_of_speech      VARCHAR(20),
    example_sentence    VARCHAR(500),
    example_translation VARCHAR(500),
    -- How to say it, written the way a Turkish speaker would read it.
    pronunciation       VARCHAR(200),
    -- When and how the word or expression is used in real life.
    usage_note          VARCHAR(1000),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT uq_catalog_items_code UNIQUE (code),
    CONSTRAINT ck_catalog_items_type CHECK (item_type IN ('WORD', 'EXPRESSION')),
    CONSTRAINT ck_catalog_items_part_of_speech CHECK (part_of_speech IN
        ('NOUN', 'VERB', 'ADJECTIVE', 'ADVERB', 'PRONOUN', 'PREPOSITION',
         'CONJUNCTION', 'NUMERAL', 'INTERJECTION', 'OTHER')),
    -- A word always has a part of speech; an expression (a whole phrase) has none.
    CONSTRAINT ck_catalog_items_word_has_part_of_speech CHECK
        ((item_type = 'WORD') = (part_of_speech IS NOT NULL))
);

-- "All items of this lesson, in order."
CREATE INDEX ix_catalog_items_lesson_position ON catalog_items (lesson_id, position);

-- ---------------------------------------------------------------------------
-- user_lessons: which lesson a user was given on which day.
--
-- Storing the assignment is what keeps "today's lesson" the same no matter
-- how often the page is refreshed.
-- ---------------------------------------------------------------------------
CREATE TABLE user_lessons (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id       BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    lesson_id     BIGINT NOT NULL REFERENCES lessons (id),
    assigned_date DATE   NOT NULL,
    completed_at  TIMESTAMPTZ,

    -- A lesson is given to a user once, and a user gets one lesson per day.
    CONSTRAINT uq_user_lessons_user_lesson UNIQUE (user_id, lesson_id),
    CONSTRAINT uq_user_lessons_user_date UNIQUE (user_id, assigned_date)
);

-- ---------------------------------------------------------------------------
-- review_progress: one user's SM-2 state for one catalog item.
--
-- Unlike before, user_id is needed here: the item is shared, so nothing else
-- says whose progress this is. A row appears when the user first meets the
-- item (by completing its lesson); no row means "not encountered yet".
-- ---------------------------------------------------------------------------
CREATE TABLE review_progress (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id          BIGINT           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    catalog_item_id  BIGINT           NOT NULL REFERENCES catalog_items (id),
    repetition_count INTEGER          NOT NULL DEFAULT 0,
    easiness_factor  DOUBLE PRECISION NOT NULL DEFAULT 2.5,
    interval_days    INTEGER          NOT NULL DEFAULT 0,
    next_review_date DATE             NOT NULL,
    status           VARCHAR(20)      NOT NULL DEFAULT 'NEW',
    last_reviewed_at TIMESTAMPTZ,
    updated_at       TIMESTAMPTZ      NOT NULL DEFAULT now(),

    CONSTRAINT uq_review_progress_user_item UNIQUE (user_id, catalog_item_id),
    CONSTRAINT ck_review_progress_status CHECK (status IN ('NEW', 'LEARNING', 'REVIEW', 'MASTERED')),
    CONSTRAINT ck_review_progress_easiness CHECK (easiness_factor >= 1.3),
    CONSTRAINT ck_review_progress_counts CHECK (repetition_count >= 0 AND interval_days >= 0)
);

-- "What does this user have to review today?"
CREATE INDEX ix_review_progress_user_next_review ON review_progress (user_id, next_review_date);

-- ---------------------------------------------------------------------------
-- daily_activity: also count finished lessons
-- ---------------------------------------------------------------------------
ALTER TABLE daily_activity
    ADD COLUMN lessons_completed INTEGER NOT NULL DEFAULT 0;
