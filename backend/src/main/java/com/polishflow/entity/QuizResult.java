package com.polishflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/** One finished quiz. Results are a history, so they are never changed after saving. */
@Entity
@Table(name = "quiz_results")
public class QuizResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(name = "total_questions", nullable = false, updatable = false)
    private int totalQuestions;

    @Column(name = "correct_answers", nullable = false, updatable = false)
    private int correctAnswers;

    @Column(name = "duration_seconds", nullable = false, updatable = false)
    private int durationSeconds;

    @CreationTimestamp
    @Column(name = "completed_at", nullable = false, updatable = false)
    private Instant completedAt;

    protected QuizResult() {
    }

    public QuizResult(User user, int totalQuestions, int correctAnswers, int durationSeconds) {
        this.user = user;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.durationSeconds = durationSeconds;
    }

    /** Score from 0 to 100. Calculated, not stored, so it can never be inconsistent. */
    public int getScorePercentage() {
        return Math.round(correctAnswers * 100f / totalQuestions);
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
