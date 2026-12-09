package com.polishflow.content;

import com.polishflow.entity.CefrLevel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the REAL lesson files that ship with the application. A mistake in a
 * content file (a typo in a field name, a duplicated word, a lesson with too
 * few items) fails the build here instead of at startup.
 */
class ContentFilesTest {

    private final CatalogContent content = new ContentLoader().load();

    @Test
    void shippedContentHasNoErrors() {
        assertThat(ContentValidator.validate(content)).isEmpty();
    }

    @Test
    void everyLevelHasLessonsNumberedWithoutGaps() {
        for (CefrLevel level : CefrLevel.values()) {
            List<Integer> sequences = content.lessons().stream()
                    .filter(lesson -> lesson.level() == level)
                    .map(LessonContent::sequence)
                    .toList();

            assertThat(sequences).as("lessons of %s", level).isNotEmpty();
            // Lessons are handed out in order, so 1, 2, 3 ... with nothing missing.
            for (int i = 0; i < sequences.size(); i++) {
                assertThat(sequences.get(i)).as("lesson order of %s", level).isEqualTo(i + 1);
            }
        }
    }

    @Test
    void everyTopicNamedByALessonExists() {
        List<String> topicCodes = content.topics().stream().map(TopicContent::code).toList();

        assertThat(content.lessons()).allSatisfy(lesson -> assertThat(topicCodes).contains(lesson.topic()));
    }
}
