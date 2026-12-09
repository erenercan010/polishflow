package com.polishflow.service;

import com.polishflow.dto.CatalogItemResponse;
import com.polishflow.dto.QuizQuestionResponse;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.QuestionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds quiz questions from catalog items. Pure logic: the caller passes in
 * the items and the random generator, so tests can use a fixed seed and get
 * the same quiz every time.
 */
public final class QuizGenerator {

    static final int OPTION_COUNT = 4;
    static final String GAP = "___";

    private QuizGenerator() {
    }

    /**
     * @param learned    items the user has met; questions are asked about these
     * @param catalog    the whole catalog; wrong options are taken from here
     * @param size       wanted number of questions (fewer if there are fewer items)
     */
    public static List<QuizQuestionResponse> generate(List<CatalogItem> learned, List<CatalogItem> catalog,
                                                      int size, Random random) {
        List<CatalogItem> pool = new ArrayList<>(learned);
        Collections.shuffle(pool, random);

        List<QuizQuestionResponse> questions = new ArrayList<>();
        for (CatalogItem item : pool) {
            if (questions.size() == size) {
                break;
            }
            List<QuestionType> types = possibleTypes(item);
            Collections.shuffle(types, random);
            for (QuestionType type : types) {
                QuizQuestionResponse question = build(type, item, catalog, random);
                if (question != null) {
                    questions.add(question);
                    break;
                }
            }
        }
        return questions;
    }

    static List<QuestionType> possibleTypes(CatalogItem item) {
        List<QuestionType> types = new ArrayList<>(List.of(QuestionType.CHOOSE_TURKISH, QuestionType.CHOOSE_POLISH));
        if (item.getItemType() == ItemType.WORD) {
            // Typing a whole sentence exactly is frustrating, so only words are typed.
            types.add(QuestionType.TYPE_POLISH);
            if (sentenceWithGap(item) != null) {
                types.add(QuestionType.COMPLETE_SENTENCE);
            }
        }
        return types;
    }

    /** @return the question, or null if this type cannot be made for the item */
    private static QuizQuestionResponse build(QuestionType type, CatalogItem item, List<CatalogItem> catalog,
                                              Random random) {
        CatalogItemResponse explanation = CatalogItemResponse.from(item);
        return switch (type) {
            case CHOOSE_TURKISH -> choice(type, item.getPolishText(), null, item.getTurkishTranslation(),
                    wrongOptions(item, catalog, CatalogItem::getTurkishTranslation, random), explanation, random);
            case CHOOSE_POLISH -> choice(type, item.getTurkishTranslation(), null, item.getPolishText(),
                    wrongOptions(item, catalog, CatalogItem::getPolishText, random), explanation, random);
            case TYPE_POLISH -> new QuizQuestionResponse(type, item.getTurkishTranslation(), null, null,
                    item.getPolishText(), explanation);
            case COMPLETE_SENTENCE -> choice(type, sentenceWithGap(item), item.getExampleTranslation(),
                    item.getPolishText(), wrongOptions(item, catalog, CatalogItem::getPolishText, random),
                    explanation, random);
        };
    }

    private static QuizQuestionResponse choice(QuestionType type, String prompt, String promptTranslation,
                                               String correct, List<String> wrong, CatalogItemResponse item,
                                               Random random) {
        if (wrong.size() < OPTION_COUNT - 1) {
            return null;
        }
        List<String> options = new ArrayList<>(wrong);
        options.add(correct);
        Collections.shuffle(options, random);
        return new QuizQuestionResponse(type, prompt, promptTranslation, options, correct, item);
    }

    /**
     * Three wrong answers. They come from items of the same kind (word or
     * expression), preferably of the same level, so they are plausible and
     * the right answer does not stand out by its length or difficulty.
     */
    static List<String> wrongOptions(CatalogItem item, List<CatalogItem> catalog,
                                     Function<CatalogItem, String> text, Random random) {
        List<CatalogItem> candidates = new ArrayList<>(catalog.stream()
                .filter(other -> !other.getId().equals(item.getId()))
                .filter(other -> other.getItemType() == item.getItemType())
                .toList());
        Collections.shuffle(candidates, random);
        // Stable sort after the shuffle: same level first, random order inside each group.
        candidates.sort(Comparator.comparing(
                other -> other.getLesson().getCefrLevel() != item.getLesson().getCefrLevel()));

        Set<String> seen = new HashSet<>();
        seen.add(normalize(text.apply(item)));
        List<String> wrong = new ArrayList<>();
        for (CatalogItem other : candidates) {
            String option = text.apply(other);
            if (wrong.size() < OPTION_COUNT - 1 && seen.add(normalize(option))) {
                wrong.add(option);
            }
        }
        return wrong;
    }

    /**
     * The example sentence with the word replaced by a gap, or null when the
     * word does not appear in it unchanged. Polish words change their ending
     * (kawa, kawę, kawy...), so many examples cannot be used this way.
     */
    static String sentenceWithGap(CatalogItem item) {
        String sentence = item.getExampleSentence();
        if (sentence == null) {
            return null;
        }
        // Whole word only, ignoring case: "nie" must not match inside "niebo".
        Pattern word = Pattern.compile("(?<!\\p{L})" + Pattern.quote(item.getPolishText()) + "(?!\\p{L})",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        Matcher matcher = word.matcher(sentence);
        return matcher.find() ? matcher.replaceFirst(GAP) : null;
    }

    private static String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }
}
