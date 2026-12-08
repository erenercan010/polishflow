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
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "vocabulary")
public class Vocabulary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many words belong to one user. LAZY = the user row is only loaded from
    // the database if the code actually calls getUser().
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(name = "polish_word", nullable = false, length = 100)
    private String polishWord;

    @Column(name = "turkish_translation", nullable = false, length = 200)
    private String turkishTranslation;

    @Column(name = "english_translation", length = 200)
    private String englishTranslation;

    @Column(name = "example_sentence", length = 500)
    private String exampleSentence;

    @Column(name = "example_translation", length = 500)
    private String exampleTranslation;

    // STRING stores "NOUN" instead of the position 0. Reordering the enum
    // later can then never change the meaning of existing rows.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WordCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;

    @Column(length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp // refreshed by Hibernate on every update
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Vocabulary() {
    }

    public Vocabulary(User user, String polishWord, String turkishTranslation,
                      WordCategory category, Difficulty difficulty) {
        this.user = user;
        this.polishWord = polishWord;
        this.turkishTranslation = turkishTranslation;
        this.category = category;
        this.difficulty = difficulty;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getPolishWord() {
        return polishWord;
    }

    public void setPolishWord(String polishWord) {
        this.polishWord = polishWord;
    }

    public String getTurkishTranslation() {
        return turkishTranslation;
    }

    public void setTurkishTranslation(String turkishTranslation) {
        this.turkishTranslation = turkishTranslation;
    }

    public String getEnglishTranslation() {
        return englishTranslation;
    }

    public void setEnglishTranslation(String englishTranslation) {
        this.englishTranslation = englishTranslation;
    }

    public String getExampleSentence() {
        return exampleSentence;
    }

    public void setExampleSentence(String exampleSentence) {
        this.exampleSentence = exampleSentence;
    }

    public String getExampleTranslation() {
        return exampleTranslation;
    }

    public void setExampleTranslation(String exampleTranslation) {
        this.exampleTranslation = exampleTranslation;
    }

    public WordCategory getCategory() {
        return category;
    }

    public void setCategory(WordCategory category) {
        this.category = category;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
