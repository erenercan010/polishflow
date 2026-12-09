package com.polishflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * How many cards a user wants to review per day. One row per user, created
 * the first time they change the goal; until then the default applies.
 */
@Entity
@Table(name = "daily_goals")
public class DailyGoal {

    public static final int DEFAULT_REVIEWS_GOAL = 20;
    public static final int MIN_REVIEWS_GOAL = 5;
    public static final int MAX_REVIEWS_GOAL = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(name = "daily_reviews_goal", nullable = false)
    private int dailyReviewsGoal;

    protected DailyGoal() {
    }

    public DailyGoal(User user) {
        this.user = user;
        this.dailyReviewsGoal = DEFAULT_REVIEWS_GOAL;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public int getDailyReviewsGoal() {
        return dailyReviewsGoal;
    }

    public void setDailyReviewsGoal(int dailyReviewsGoal) {
        this.dailyReviewsGoal = dailyReviewsGoal;
    }
}
