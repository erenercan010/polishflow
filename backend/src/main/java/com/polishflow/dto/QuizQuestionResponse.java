package com.polishflow.dto;

import com.polishflow.entity.QuestionType;

import java.util.List;

/**
 * One quiz question. The correct answer is included: the browser checks the
 * answer itself so feedback is instant (see QuizService for why that is fine).
 *
 * @param prompt            what the learner sees: a word, a translation or a sentence with "___"
 * @param promptTranslation for sentence questions, the sentence's Turkish translation as a hint
 * @param options           four choices in random order; null for typed answers
 * @param item              the full catalog item, shown as explanation after answering
 */
public record QuizQuestionResponse(
        QuestionType type,
        String prompt,
        String promptTranslation,
        List<String> options,
        String correctAnswer,
        CatalogItemResponse item) {
}
