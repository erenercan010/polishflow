-- Grammar details of catalog words. All columns are optional: a field that
-- does not apply to a word (e.g. gender for a verb) stays NULL. Existing rows,
-- user progress and every other table are untouched.
ALTER TABLE catalog_items
    -- Nouns: Polish gender. Masculine is split the way Polish grammar needs it
    -- (it decides the plural and the accusative): personal (student),
    -- animate (pies) and inanimate (stół). PLURAL_ONLY: pieniądze, drzwi.
    ADD COLUMN grammatical_gender VARCHAR(30),
    -- Nouns: nominative plural, e.g. sklep -> sklepy.
    ADD COLUMN plural_form        VARCHAR(200),
    -- Verbs: imperfective (robić), perfective (zrobić) or both (aresztować).
    ADD COLUMN verb_aspect        VARCHAR(20),
    -- Verbs: the other member of the aspect pair, e.g. robić <-> zrobić.
    ADD COLUMN aspect_pair        VARCHAR(200),
    -- Verbs: main forms, e.g. {"tense":"PRESENT","ja":"robię",...,"imperative":"rób"}.
    ADD COLUMN verb_conjugation   JSONB,

    ADD CONSTRAINT ck_catalog_items_gender CHECK (grammatical_gender IN
        ('MASCULINE_PERSONAL', 'MASCULINE_ANIMATE', 'MASCULINE_INANIMATE', 'FEMININE', 'NEUTER', 'PLURAL_ONLY')),
    ADD CONSTRAINT ck_catalog_items_aspect CHECK (verb_aspect IN ('IMPERFECTIVE', 'PERFECTIVE', 'BIASPECTUAL'));
