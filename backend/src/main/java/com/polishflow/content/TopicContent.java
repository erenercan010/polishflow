package com.polishflow.content;

/** One entry of content/topics.json. */
public record TopicContent(String code, String nameTr, String nameEn, int sortOrder) {
}
