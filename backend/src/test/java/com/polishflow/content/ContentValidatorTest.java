package com.polishflow.content;

import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.PartOfSpeech;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ContentValidatorTest {

    private static final TopicContent SHOPPING = new TopicContent("SHOPPING", "Alışveriş", "Shopping", 1);

    @Test
    void acceptsAWellFormedLesson() {
        assertThat(validate(lesson("l1", 1, validItems("a")))).isEmpty();
    }

    @Test
    void rejectsALessonWithTooFewWords() {
        List<ItemContent> items = validItems("a");
        items.removeIf(item -> item.type() == ItemType.WORD && !item.code().endsWith("w1"));

        assertThat(validate(lesson("l1", 1, items))).anyMatch(error -> error.contains("has 1 words"));
    }

    @Test
    void rejectsAnUnknownTopic() {
        LessonContent lesson = new LessonContent("l1", CefrLevel.A1, 1, "NO_SUCH_TOPIC", "Title", validItems("a"));

        assertThat(validate(lesson)).anyMatch(error -> error.contains("unknown topic NO_SUCH_TOPIC"));
    }

    @Test
    void rejectsTwoLessonsInTheSameSlot() {
        List<String> errors = validate(lesson("l1", 1, validItems("a")), lesson("l2", 1, validItems("b")));

        assertThat(errors).anyMatch(error -> error.contains("already has level A1 sequence 1"));
    }

    @Test
    void rejectsTheSamePolishTextInTwoLessons() {
        // Both lessons use the prefix "a", so every Polish text is repeated.
        List<ItemContent> second = validItems("a").stream()
                .map(item -> new ItemContent("other-" + item.code(), item.type(), item.polish(), item.turkish(),
                        null, item.partOfSpeech(), null, null, null, null))
                .toList();

        List<String> errors = validate(lesson("l1", 1, validItems("a")), lesson("l2", 2, second));

        assertThat(errors).anyMatch(error -> error.contains("appears in more than one item"));
    }

    @Test
    void rejectsAWordWithoutPartOfSpeechAndAnExpressionWithOne() {
        List<ItemContent> items = validItems("a");
        items.set(0, new ItemContent("bad-word", ItemType.WORD, "zły", "kötü", null, null, null, null, null, null));
        items.set(items.size() - 1, new ItemContent("bad-expression", ItemType.EXPRESSION, "Do widzenia.",
                "Hoşça kalın.", null, PartOfSpeech.NOUN, null, null, null, null));

        List<String> errors = validate(lesson("l1", 1, items));

        assertThat(errors).anyMatch(error -> error.startsWith("item bad-word"));
        assertThat(errors).anyMatch(error -> error.startsWith("item bad-expression"));
    }

    @Test
    void rejectsAnExampleWithoutItsTranslation() {
        List<ItemContent> items = validItems("a");
        items.set(0, new ItemContent("lonely", ItemType.WORD, "dom", "ev", null, PartOfSpeech.NOUN,
                "To jest dom.", null, null, null));

        assertThat(validate(lesson("l1", 1, items))).anyMatch(error -> error.contains("must be given together"));
    }

    private static List<String> validate(LessonContent... lessons) {
        return ContentValidator.validate(new CatalogContent(List.of(SHOPPING), List.of(lessons)));
    }

    private static LessonContent lesson(String code, int sequence, List<ItemContent> items) {
        return new LessonContent(code, CefrLevel.A1, sequence, "SHOPPING", "Title", items);
    }

    /** Five words and three expressions: the smallest lesson that is allowed. */
    private static List<ItemContent> validItems(String prefix) {
        List<ItemContent> items = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            items.add(new ItemContent(prefix + "-w" + i, ItemType.WORD, prefix + " słowo " + i, "kelime " + i,
                    null, PartOfSpeech.NOUN, null, null, null, null));
        }
        for (int i = 1; i <= 3; i++) {
            items.add(new ItemContent(prefix + "-e" + i, ItemType.EXPRESSION, prefix + " zdanie " + i,
                    "cümle " + i, null, null, null, null, null, null));
        }
        return items;
    }
}
