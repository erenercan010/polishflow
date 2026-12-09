package com.polishflow.dto;

import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.Lesson;
import com.polishflow.entity.PartOfSpeech;

public record CatalogItemResponse(
        Long id,
        ItemType type,
        String polishText,
        String turkishTranslation,
        String englishTranslation,
        PartOfSpeech partOfSpeech,
        String exampleSentence,
        String exampleTranslation,
        String pronunciation,
        String usageNote,
        CefrLevel cefrLevel,
        String topicCode,
        String topicName,
        String lessonTitle) {

    public static CatalogItemResponse from(CatalogItem item) {
        Lesson lesson = item.getLesson();
        return new CatalogItemResponse(item.getId(), item.getItemType(), item.getPolishText(),
                item.getTurkishTranslation(), item.getEnglishTranslation(), item.getPartOfSpeech(),
                item.getExampleSentence(), item.getExampleTranslation(), item.getPronunciation(),
                item.getUsageNote(), lesson.getCefrLevel(), lesson.getTopic().getCode(),
                lesson.getTopic().getNameTr(), lesson.getTitleTr());
    }
}
