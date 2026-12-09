package com.polishflow.service;

import com.polishflow.content.ContentLoader;
import com.polishflow.content.ItemContent;
import com.polishflow.content.LessonContent;
import com.polishflow.dto.QuizQuestionResponse;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.Lesson;
import com.polishflow.entity.PartOfSpeech;
import com.polishflow.entity.QuestionType;
import com.polishflow.entity.Topic;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class QuizGeneratorTest {

    private static final Lesson A1 = lesson(CefrLevel.A1);
    private static final Lesson B2 = lesson(CefrLevel.B2);

    @Test
    void sentenceGapReplacesTheWholeWordIgnoringCase() {
        CatalogItem bread = word(1, "chleb", "ekmek", "Chleb jest świeży.", A1);
        assertThat(QuizGenerator.sentenceWithGap(bread)).isEqualTo("___ jest świeży.");
    }

    @Test
    void sentenceGapIsNotMadeInsideAnotherWord() {
        // "nie" appears inside "niebo", which must not become "___bo".
        CatalogItem no = word(1, "nie", "hayır", "Niebo jest niebieskie.", A1);
        assertThat(QuizGenerator.sentenceWithGap(no)).isNull();
    }

    @Test
    void aWordWhoseFormChangesInTheExampleGetsNoSentenceQuestion() {
        CatalogItem coffee = word(1, "kawa", "kahve", "Poproszę kawę.", A1);

        assertThat(QuizGenerator.sentenceWithGap(coffee)).isNull();
        assertThat(QuizGenerator.possibleTypes(coffee)).doesNotContain(QuestionType.COMPLETE_SENTENCE);
    }

    @Test
    void expressionsAreNeverTyped() {
        CatalogItem expression = expression(1, "Dzień dobry.", "İyi günler.", A1);

        assertThat(QuizGenerator.possibleTypes(expression))
                .containsExactlyInAnyOrder(QuestionType.CHOOSE_TURKISH, QuestionType.CHOOSE_POLISH);
    }

    @Test
    void wrongOptionsAreOfTheSameKindPreferablyTheSameLevelAndNeverTheAnswer() {
        CatalogItem bread = word(1, "chleb", "ekmek", null, A1);
        List<CatalogItem> catalog = List.of(bread,
                word(2, "mleko", "süt", null, A1),
                word(3, "woda", "su", null, A1),
                word(4, "ser", "peynir", null, A1),
                word(5, "urząd", "resmî daire", null, B2),
                word(6, "pieczywo", "EKMEK ", null, A1), // same meaning, differently written
                expression(7, "Dzień dobry.", "İyi günler.", A1));

        List<String> wrong = QuizGenerator.wrongOptions(bread, catalog, CatalogItem::getTurkishTranslation,
                new Random(1));

        assertThat(wrong).containsExactlyInAnyOrder("süt", "su", "peynir");
    }

    @Test
    void theSameSeedGivesTheSameQuiz() {
        List<CatalogItem> items = smallCatalog();

        assertThat(QuizGenerator.generate(items, items, 5, new Random(42)))
                .isEqualTo(QuizGenerator.generate(items, items, 5, new Random(42)));
    }

    @Test
    void asksAtMostOneQuestionPerItem() {
        List<CatalogItem> items = smallCatalog();

        List<QuizQuestionResponse> quiz = QuizGenerator.generate(items, items, 50, new Random(7));

        assertThat(quiz).hasSize(items.size());
        assertThat(quiz).extracting(question -> question.item().id()).doesNotHaveDuplicates();
    }

    /** Runs the generator over every item of the real content files. */
    @Test
    void everyShippedItemProducesValidQuestions() {
        List<CatalogItem> catalog = shippedCatalog();

        for (int seed = 0; seed < 20; seed++) {
            List<QuizQuestionResponse> quiz = QuizGenerator.generate(catalog, catalog, catalog.size(), new Random(seed));

            assertThat(quiz).hasSize(catalog.size());
            for (QuizQuestionResponse question : quiz) {
                if (question.type() == QuestionType.TYPE_POLISH) {
                    assertThat(question.options()).isNull();
                } else {
                    assertThat(question.options()).hasSize(4).doesNotHaveDuplicates().contains(question.correctAnswer());
                }
                if (question.type() == QuestionType.COMPLETE_SENTENCE) {
                    assertThat(question.prompt()).contains(QuizGenerator.GAP);
                    assertThat(question.promptTranslation()).isNotBlank();
                }
            }
        }
    }

    private static List<CatalogItem> smallCatalog() {
        return List.of(
                word(1, "chleb", "ekmek", "Poproszę chleb.", A1),
                word(2, "mleko", "süt", "Mleko jest zimne.", A1),
                word(3, "woda", "su", null, A1),
                word(4, "ser", "peynir", null, A1),
                word(5, "sklep", "dükkân", "Sklep jest otwarty.", A1),
                expression(6, "Dzień dobry.", "İyi günler.", A1),
                expression(7, "Dziękuję bardzo.", "Çok teşekkürler.", A1),
                expression(8, "Do widzenia.", "Hoşça kalın.", A1),
                expression(9, "Przepraszam.", "Özür dilerim.", A1));
    }

    private static List<CatalogItem> shippedCatalog() {
        List<CatalogItem> items = new ArrayList<>();
        long id = 1;
        for (LessonContent source : new ContentLoader().load().lessons()) {
            Lesson lesson = lesson(source.level());
            for (ItemContent content : source.items()) {
                CatalogItem item = new CatalogItem(content.code());
                ReflectionTestUtils.setField(item, "id", id++);
                item.setLesson(lesson);
                item.setItemType(content.type());
                item.setPartOfSpeech(content.partOfSpeech());
                item.setPolishText(content.polish());
                item.setTurkishTranslation(content.turkish());
                item.setExampleSentence(content.example());
                item.setExampleTranslation(content.exampleTranslation());
                items.add(item);
            }
        }
        return items;
    }

    private static Lesson lesson(CefrLevel level) {
        Topic topic = new Topic("SHOPPING");
        topic.setNameTr("Alışveriş");
        Lesson lesson = new Lesson("lesson-" + level);
        lesson.setCefrLevel(level);
        lesson.setTopic(topic);
        lesson.setTitleTr("Lesson");
        return lesson;
    }

    private static CatalogItem word(long id, String polish, String turkish, String example, Lesson lesson) {
        CatalogItem item = item(id, ItemType.WORD, polish, turkish, lesson);
        item.setPartOfSpeech(PartOfSpeech.NOUN);
        item.setExampleSentence(example);
        item.setExampleTranslation(example == null ? null : "çeviri");
        return item;
    }

    private static CatalogItem expression(long id, String polish, String turkish, Lesson lesson) {
        return item(id, ItemType.EXPRESSION, polish, turkish, lesson);
    }

    private static CatalogItem item(long id, ItemType type, String polish, String turkish, Lesson lesson) {
        CatalogItem item = new CatalogItem("item-" + id);
        ReflectionTestUtils.setField(item, "id", id);
        item.setLesson(lesson);
        item.setItemType(type);
        item.setPolishText(polish);
        item.setTurkishTranslation(turkish);
        return item;
    }
}
