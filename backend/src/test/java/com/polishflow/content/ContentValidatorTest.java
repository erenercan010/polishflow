package com.polishflow.content;

import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.GrammaticalGender;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.PartOfSpeech;
import com.polishflow.entity.VerbAspect;
import com.polishflow.entity.VerbConjugation;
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
                        null, item.partOfSpeech(), null, null, null, null, null, null, null, null, null))
                .toList();

        List<String> errors = validate(lesson("l1", 1, validItems("a")), lesson("l2", 2, second));

        assertThat(errors).anyMatch(error -> error.contains("appears in more than one item"));
    }

    @Test
    void rejectsAWordWithoutPartOfSpeechAndAnExpressionWithOne() {
        List<ItemContent> items = validItems("a");
        items.set(0, new ItemContent("bad-word", ItemType.WORD, "zły", "kötü", null, null, null, null, null, null, null, null, null, null, null));
        items.set(items.size() - 1, new ItemContent("bad-expression", ItemType.EXPRESSION, "Do widzenia.",
                "Hoşça kalın.", null, PartOfSpeech.NOUN, null, null, null, null, null, null, null, null, null));

        List<String> errors = validate(lesson("l1", 1, items));

        assertThat(errors).anyMatch(error -> error.startsWith("item bad-word"));
        assertThat(errors).anyMatch(error -> error.startsWith("item bad-expression"));
    }

    @Test
    void rejectsAnExampleWithoutItsTranslation() {
        List<ItemContent> items = validItems("a");
        items.set(0, new ItemContent("lonely", ItemType.WORD, "dom", "ev", null, PartOfSpeech.NOUN,
                "To jest dom.", null, null, null, null, null, null, null, null));

        assertThat(validate(lesson("l1", 1, items))).anyMatch(error -> error.contains("must be given together"));
    }

    @Test
    void acceptsCompleteNounAndVerbGrammar() {
        List<ItemContent> items = validItems("a");
        items.set(0, noun("dom", GrammaticalGender.MASCULINE_INANIMATE, "domy"));
        items.set(1, verb("robić", VerbAspect.IMPERFECTIVE, "zrobić", ROBIC));

        assertThat(validate(lesson("l1", 1, items))).isEmpty();
    }

    @Test
    void rejectsGrammarOnTheWrongKindOfWord() {
        List<ItemContent> items = validItems("a");
        items.set(0, new ItemContent("adj", ItemType.WORD, "duży", "büyük", null, PartOfSpeech.ADJECTIVE,
                null, null, null, null, GrammaticalGender.FEMININE, null, VerbAspect.PERFECTIVE, null, null));

        List<String> errors = validate(lesson("l1", 1, items));

        assertThat(errors).anyMatch(error -> error.contains("only for nouns"));
        assertThat(errors).anyMatch(error -> error.contains("only for verbs"));
    }

    @Test
    void rejectsAnIncompleteConjugationOrAWrongTense() {
        VerbConjugation missing = new VerbConjugation(VerbConjugation.Tense.PRESENT, "robię", null, "robi",
                "robimy", "robicie", "robią", "robił", "robiła", "rób");
        List<ItemContent> items = validItems("a");
        items.set(0, verb("robić", VerbAspect.IMPERFECTIVE, "zrobić", missing));
        items.set(1, verb("zrobić", VerbAspect.PERFECTIVE, "robić", ROBIC)); // PRESENT for a perfective verb

        List<String> errors = validate(lesson("l1", 1, items));

        assertThat(errors).anyMatch(error -> error.contains("all six persons"));
        assertThat(errors).anyMatch(error -> error.contains("does not match the aspect"));
    }

    private static final VerbConjugation ROBIC = new VerbConjugation(VerbConjugation.Tense.PRESENT,
            "robię", "robisz", "robi", "robimy", "robicie", "robią", "robił", "robiła", "rób");

    private static ItemContent noun(String polish, GrammaticalGender gender, String plural) {
        return new ItemContent("n-" + polish, ItemType.WORD, polish, "isim", null, PartOfSpeech.NOUN,
                null, null, null, null, gender, plural, null, null, null);
    }

    private static ItemContent verb(String polish, VerbAspect aspect, String pair, VerbConjugation forms) {
        return new ItemContent("v-" + polish, ItemType.WORD, polish, "fiil", null, PartOfSpeech.VERB,
                null, null, null, null, null, null, aspect, pair, forms);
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
                    null, PartOfSpeech.NOUN, null, null, null, null, null, null, null, null, null));
        }
        for (int i = 1; i <= 3; i++) {
            items.add(new ItemContent(prefix + "-e" + i, ItemType.EXPRESSION, prefix + " zdanie " + i,
                    "cümle " + i, null, null, null, null, null, null, null, null, null, null, null));
        }
        return items;
    }
}
