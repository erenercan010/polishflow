package com.polishflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

/**
 * One user's spaced repetition (SM-2) state for one catalog item.
 * <p>
 * The catalog is shared, so this is where everything personal lives. A row is
 * created when the user first meets the item; no row means "not seen yet".
 */
@Entity
@Table(name = "review_progress")
public class ReviewProgress {

    /** SM-2 starts every word at an easiness factor of 2.5. */
    public static final double INITIAL_EASINESS_FACTOR = 2.5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "catalog_item_id", nullable = false, updatable = false)
    private CatalogItem catalogItem;

    /** Number of successful reviews in a row. */
    @Column(name = "repetition_count", nullable = false)
    private int repetitionCount;

    /** How easy the word is for this user; never below 1.3. */
    @Column(name = "easiness_factor", nullable = false)
    private double easinessFactor;

    /** Days between the last review and the next one. */
    @Column(name = "interval_days", nullable = false)
    private int intervalDays;

    @Column(name = "next_review_date", nullable = false)
    private LocalDate nextReviewDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LearningStatus status;

    @Column(name = "last_reviewed_at")
    private Instant lastReviewedAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ReviewProgress() {
    }

    /** Creates the starting state for an item the user has just met. */
    public ReviewProgress(User user, CatalogItem catalogItem, LocalDate firstReviewDate) {
        this.user = user;
        this.catalogItem = catalogItem;
        this.repetitionCount = 0;
        this.easinessFactor = INITIAL_EASINESS_FACTOR;
        this.intervalDays = 0;
        this.nextReviewDate = firstReviewDate;
        this.status = LearningStatus.NEW;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public CatalogItem getCatalogItem() {
        return catalogItem;
    }

    public int getRepetitionCount() {
        return repetitionCount;
    }

    public void setRepetitionCount(int repetitionCount) {
        this.repetitionCount = repetitionCount;
    }

    public double getEasinessFactor() {
        return easinessFactor;
    }

    public void setEasinessFactor(double easinessFactor) {
        this.easinessFactor = easinessFactor;
    }

    public int getIntervalDays() {
        return intervalDays;
    }

    public void setIntervalDays(int intervalDays) {
        this.intervalDays = intervalDays;
    }

    public LocalDate getNextReviewDate() {
        return nextReviewDate;
    }

    public void setNextReviewDate(LocalDate nextReviewDate) {
        this.nextReviewDate = nextReviewDate;
    }

    public LearningStatus getStatus() {
        return status;
    }

    public void setStatus(LearningStatus status) {
        this.status = status;
    }

    public Instant getLastReviewedAt() {
        return lastReviewedAt;
    }

    public void setLastReviewedAt(Instant lastReviewedAt) {
        this.lastReviewedAt = lastReviewedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
