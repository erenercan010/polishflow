package com.polishflow.content;

import com.polishflow.entity.GrammaticalGender;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.PartOfSpeech;
import com.polishflow.entity.VerbAspect;
import com.polishflow.entity.VerbConjugation;

/**
 * One word or expression inside a lesson file. The grammar fields are
 * optional: gender and plural for nouns; aspect, its pair and the
 * conjugation for verbs.
 */
public record ItemContent(
        String code,
        ItemType type,
        String polish,
        String turkish,
        String english,
        PartOfSpeech partOfSpeech,
        String example,
        String exampleTranslation,
        String pronunciation,
        String usageNote,
        GrammaticalGender gender,
        String plural,
        VerbAspect aspect,
        String aspectPair,
        VerbConjugation conjugation) {
}
