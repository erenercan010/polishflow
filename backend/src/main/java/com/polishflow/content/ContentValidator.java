package com.polishflow.content;

import com.polishflow.entity.ItemType;
import com.polishflow.entity.PartOfSpeech;
import com.polishflow.entity.VerbAspect;
import com.polishflow.entity.VerbConjugation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Checks the content files for mistakes before anything is written to the
 * database. The same checks run in a unit test, so a broken lesson file is
 * caught by "mvn test" long before the application is started.
 */
public final class ContentValidator {

    static final int MIN_WORDS = 5;
    static final int MAX_WORDS = 10;
    static final int MIN_EXPRESSIONS = 3;
    static final int MAX_EXPRESSIONS = 5;

    private ContentValidator() {
    }

    /** @return a description of every problem found; empty when the content is fine */
    public static List<String> validate(CatalogContent content) {
        List<String> errors = new ArrayList<>();

        Set<String> topicCodes = new HashSet<>();
        for (TopicContent topic : content.topics()) {
            requireText(errors, "topic", topic.code(), "code", topic.code(), 50);
            requireText(errors, "topic", topic.code(), "nameTr", topic.nameTr(), 100);
            requireText(errors, "topic", topic.code(), "nameEn", topic.nameEn(), 100);
            if (!topicCodes.add(topic.code())) {
                errors.add("topic code used twice: " + topic.code());
            }
        }

        Set<String> lessonCodes = new HashSet<>();
        Set<String> lessonSlots = new HashSet<>();
        Set<String> itemCodes = new HashSet<>();
        Set<String> polishTexts = new HashSet<>();

        for (LessonContent lesson : content.lessons()) {
            String where = "lesson " + lesson.code();
            requireText(errors, "lesson", lesson.code(), "code", lesson.code(), 100);
            requireText(errors, "lesson", lesson.code(), "title", lesson.title(), 200);
            if (lesson.level() == null) {
                errors.add(where + ": level is missing");
            }
            if (lesson.sequence() < 1) {
                errors.add(where + ": sequence must be 1 or higher");
            }
            if (!lessonCodes.add(lesson.code())) {
                errors.add("lesson code used twice: " + lesson.code());
            }
            if (!lessonSlots.add(lesson.level() + "#" + lesson.sequence())) {
                errors.add(where + ": another lesson already has level " + lesson.level()
                        + " sequence " + lesson.sequence());
            }
            if (!topicCodes.contains(lesson.topic())) {
                errors.add(where + ": unknown topic " + lesson.topic());
            }

            List<ItemContent> items = lesson.items() == null ? List.of() : lesson.items();
            long words = items.stream().filter(item -> item.type() == ItemType.WORD).count();
            long expressions = items.stream().filter(item -> item.type() == ItemType.EXPRESSION).count();
            if (words < MIN_WORDS || words > MAX_WORDS) {
                errors.add(where + ": has " + words + " words, expected " + MIN_WORDS + "-" + MAX_WORDS);
            }
            if (expressions < MIN_EXPRESSIONS || expressions > MAX_EXPRESSIONS) {
                errors.add(where + ": has " + expressions + " expressions, expected "
                        + MIN_EXPRESSIONS + "-" + MAX_EXPRESSIONS);
            }

            for (ItemContent item : items) {
                validateItem(errors, item);
                if (!itemCodes.add(item.code())) {
                    errors.add("item code used twice: " + item.code());
                }
                // The same Polish text in two lessons would be shown as "new" twice.
                if (item.polish() != null && !polishTexts.add(item.polish().toLowerCase())) {
                    errors.add("Polish text appears in more than one item: " + item.polish());
                }
            }
        }
        return errors;
    }

    private static void validateItem(List<String> errors, ItemContent item) {
        String code = item.code();
        requireText(errors, "item", code, "code", code, 100);
        requireText(errors, "item", code, "polish", item.polish(), 200);
        requireText(errors, "item", code, "turkish", item.turkish(), 300);
        limit(errors, code, "english", item.english(), 300);
        limit(errors, code, "example", item.example(), 500);
        limit(errors, code, "exampleTranslation", item.exampleTranslation(), 500);
        limit(errors, code, "pronunciation", item.pronunciation(), 200);
        limit(errors, code, "usageNote", item.usageNote(), 1000);

        if (item.type() == null) {
            errors.add("item " + code + ": type is missing");
        } else if ((item.type() == ItemType.WORD) != (item.partOfSpeech() != null)) {
            errors.add("item " + code + ": a WORD needs partOfSpeech and an EXPRESSION must not have one");
        }
        validateGrammar(errors, item);
        // An example without its translation (or the reverse) is of no use to a learner.
        if ((item.example() == null) != (item.exampleTranslation() == null)) {
            errors.add("item " + code + ": example and exampleTranslation must be given together");
        }
    }

    /** Grammar fields belong to one kind of word each, and a conjugation must be complete. */
    private static void validateGrammar(List<String> errors, ItemContent item) {
        String code = item.code();
        boolean noun = item.partOfSpeech() == PartOfSpeech.NOUN;
        boolean verb = item.partOfSpeech() == PartOfSpeech.VERB;
        if (!noun && (item.gender() != null || item.plural() != null)) {
            errors.add("item " + code + ": gender and plural are only for nouns");
        }
        if (!verb && (item.aspect() != null || item.aspectPair() != null || item.conjugation() != null)) {
            errors.add("item " + code + ": aspect, aspectPair and conjugation are only for verbs");
        }
        limit(errors, code, "plural", item.plural(), 200);
        limit(errors, code, "aspectPair", item.aspectPair(), 200);

        VerbConjugation forms = item.conjugation();
        if (forms == null) {
            return;
        }
        if (item.aspect() == null) {
            errors.add("item " + code + ": a conjugation needs the verb's aspect");
        }
        if (forms.tense() == null || blank(forms.ja()) || blank(forms.ty()) || blank(forms.onOna())
                || blank(forms.my()) || blank(forms.wy()) || blank(forms.oni())
                || blank(forms.pastMasculine()) || blank(forms.pastFeminine())) {
            errors.add("item " + code + ": conjugation needs tense, all six persons and both past forms");
        }
        // Perfective verbs have no present tense: their non-past forms are the future.
        if (item.aspect() == VerbAspect.PERFECTIVE && forms.tense() == VerbConjugation.Tense.PRESENT
                || item.aspect() == VerbAspect.IMPERFECTIVE && forms.tense() == VerbConjugation.Tense.FUTURE) {
            errors.add("item " + code + ": conjugation tense does not match the aspect");
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static void requireText(List<String> errors, String kind, String code, String field,
                                    String value, int maxLength) {
        if (value == null || value.isBlank()) {
            errors.add(kind + " " + code + ": " + field + " is missing");
        } else {
            limit(errors, code, field, value, maxLength);
        }
    }

    private static void limit(List<String> errors, String code, String field, String value, int maxLength) {
        if (value != null && value.length() > maxLength) {
            errors.add(code + ": " + field + " is longer than " + maxLength + " characters");
        }
    }

    /** Formats the problems for an exception message. */
    public static String describe(List<String> errors) {
        return errors.stream().collect(Collectors.joining("\n - ", "Content files are invalid:\n - ", ""));
    }
}
