package com.polishflow.content;

import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.PartOfSpeech;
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

    @Test
    void everyShippedNounHasAGenderAndEveryVerbItsAspectAndForms() {
        List<ItemContent> items = content.lessons().stream().flatMap(lesson -> lesson.items().stream()).toList();

        assertThat(items).filteredOn(item -> item.partOfSpeech() == PartOfSpeech.NOUN)
                .allSatisfy(noun -> assertThat(noun.gender()).as("gender of %s", noun.code()).isNotNull());
        assertThat(items).filteredOn(item -> item.partOfSpeech() == PartOfSpeech.VERB)
                .allSatisfy(verb -> {
                    assertThat(verb.aspect()).as("aspect of %s", verb.code()).isNotNull();
                    assertThat(verb.conjugation()).as("conjugation of %s", verb.code()).isNotNull();
                });
    }
}
