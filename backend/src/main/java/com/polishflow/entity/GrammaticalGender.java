package com.polishflow.entity;

/**
 * Gender of a Polish noun. Must match ck_catalog_items_gender.
 * Masculine has three subgenders because they inflect differently:
 * personal (student → studenci), animate (pies → psy, accusative = genitive)
 * and inanimate (stół → stoły).
 */
public enum GrammaticalGender {
    MASCULINE_PERSONAL, MASCULINE_ANIMATE, MASCULINE_INANIMATE, FEMININE, NEUTER, PLURAL_ONLY
}
