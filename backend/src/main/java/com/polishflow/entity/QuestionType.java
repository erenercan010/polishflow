package com.polishflow.entity;

/** The kinds of quiz question. */
public enum QuestionType {
    /** Polish shown, choose the Turkish meaning. */
    CHOOSE_TURKISH,
    /** Turkish shown, choose the Polish word or expression. */
    CHOOSE_POLISH,
    /** Turkish shown, type the Polish word. */
    TYPE_POLISH,
    /** Example sentence with a gap, choose the missing word. */
    COMPLETE_SENTENCE
}
