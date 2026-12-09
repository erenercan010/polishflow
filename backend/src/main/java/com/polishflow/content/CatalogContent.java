package com.polishflow.content;

import java.util.List;

/** Everything read from the content files. */
public record CatalogContent(List<TopicContent> topics, List<LessonContent> lessons) {
}
