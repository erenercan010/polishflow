package com.polishflow.dto;

import com.polishflow.entity.CefrLevel;

import java.time.Instant;
import java.util.List;

/** Today's lesson with its words and expressions in lesson order. */
public record DailyLessonResponse(
        String title,
        String topicName,
        CefrLevel cefrLevel,
        int sequenceNumber,
        Instant completedAt,
        List<CatalogItemResponse> words,
        List<CatalogItemResponse> expressions) {
}
