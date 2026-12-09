package com.polishflow.entity;

/** Aspect of a Polish verb. Must match ck_catalog_items_aspect. */
public enum VerbAspect {
    /** An action in progress or repeated: robić, czytać. Has a present tense. */
    IMPERFECTIVE,
    /** A completed action: zrobić, przeczytać. Its non-past forms mean the future. */
    PERFECTIVE,
    /** One form for both: aresztować, anulować. */
    BIASPECTUAL
}
