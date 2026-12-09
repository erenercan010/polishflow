package com.polishflow.content;

import com.polishflow.entity.ItemType;
import com.polishflow.entity.PartOfSpeech;

/** One word or expression inside a lesson file. */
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
        String usageNote) {
}
