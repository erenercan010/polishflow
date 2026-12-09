package com.polishflow.content;

import com.polishflow.entity.CefrLevel;

import java.util.List;

/** One lesson file from content/lessons. The order of the items is their order in the lesson. */
public record LessonContent(
        String code,
        CefrLevel level,
        int sequence,
        String topic,
        String title,
        List<ItemContent> items) {
}
