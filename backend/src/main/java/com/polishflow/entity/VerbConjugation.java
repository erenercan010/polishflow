package com.polishflow.entity;

/**
 * The forms a learner needs to use a verb, stored as JSON in
 * catalog_items.verb_conjugation.
 *
 * @param tense         PRESENT for imperfective verbs; FUTURE for perfective
 *                      ones, whose "present" forms mean the future (zrobię = I will do)
 * @param ja            1st person singular: robię
 * @param ty            2nd person singular: robisz
 * @param onOna         3rd person singular: robi
 * @param my            1st person plural: robimy
 * @param wy            2nd person plural: robicie
 * @param oni           3rd person plural: robią
 * @param pastMasculine past tense, 3rd person masculine: robił
 * @param pastFeminine  past tense, 3rd person feminine: robiła
 * @param imperative    imperative, 2nd person singular: rób (may be null)
 */
public record VerbConjugation(
        Tense tense,
        String ja,
        String ty,
        String onOna,
        String my,
        String wy,
        String oni,
        String pastMasculine,
        String pastFeminine,
        String imperative) {

    public enum Tense { PRESENT, FUTURE }
}
