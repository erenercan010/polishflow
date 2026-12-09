package com.polishflow.entity;

/** Where a word is in the learning process. Must match ck_review_progress_status. */
public enum LearningStatus {
    /** Met in a lesson, never reviewed yet. */
    NEW,
    /** Reviewed, but not yet remembered reliably. */
    LEARNING,
    /** Remembered; shown again at growing intervals. */
    REVIEW,
    /** Remembered over a long interval. */
    MASTERED
}
