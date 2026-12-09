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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

/**
 * A word or expression of the shared catalog. It belongs to the application,
 * not to a user: there is one row no matter how many people learn it.
 */
@Entity
@Table(name = "catalog_items")
public class CatalogItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false, length = 100)
    private String code;

    /** The lesson that introduces this item. Its level and topic are the item's. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @Column(nullable = false)
    private int position;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 20)
    private ItemType itemType;

    @Column(name = "polish_text", nullable = false, length = 200)
    private String polishText;

    @Column(name = "turkish_translation", nullable = false, length = 300)
    private String turkishTranslation;

    @Column(name = "english_translation", length = 300)
    private String englishTranslation;

    /** Only set for words; an expression has no single part of speech. */
    @Enumerated(EnumType.STRING)
    @Column(name = "part_of_speech", length = 20)
    private PartOfSpeech partOfSpeech;

    @Column(name = "example_sentence", length = 500)
    private String exampleSentence;

    @Column(name = "example_translation", length = 500)
    private String exampleTranslation;

    @Column(length = 200)
    private String pronunciation;

    @Column(name = "usage_note", length = 1000)
    private String usageNote;

    // Grammar (V7). Each one is null when it does not apply to the word.
    @Enumerated(EnumType.STRING)
    @Column(name = "grammatical_gender", length = 30)
    private GrammaticalGender grammaticalGender;

    @Column(name = "plural_form", length = 200)
    private String pluralForm;

    @Enumerated(EnumType.STRING)
    @Column(name = "verb_aspect", length = 20)
    private VerbAspect verbAspect;

    @Column(name = "aspect_pair", length = 200)
    private String aspectPair;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "verb_conjugation", columnDefinition = "jsonb")
    private VerbConjugation verbConjugation;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CatalogItem() {
    }

    public CatalogItem(String code) {
        this.code = code;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public void setLesson(Lesson lesson) {
        this.lesson = lesson;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public ItemType getItemType() {
        return itemType;
    }

    public void setItemType(ItemType itemType) {
        this.itemType = itemType;
    }

    public String getPolishText() {
        return polishText;
    }

    public void setPolishText(String polishText) {
        this.polishText = polishText;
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

    public PartOfSpeech getPartOfSpeech() {
        return partOfSpeech;
    }

    public void setPartOfSpeech(PartOfSpeech partOfSpeech) {
        this.partOfSpeech = partOfSpeech;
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

    public String getPronunciation() {
        return pronunciation;
    }

    public void setPronunciation(String pronunciation) {
        this.pronunciation = pronunciation;
    }

    public String getUsageNote() {
        return usageNote;
    }

    public void setUsageNote(String usageNote) {
        this.usageNote = usageNote;
    }

    public GrammaticalGender getGrammaticalGender() {
        return grammaticalGender;
    }

    public void setGrammaticalGender(GrammaticalGender grammaticalGender) {
        this.grammaticalGender = grammaticalGender;
    }

    public String getPluralForm() {
        return pluralForm;
    }

    public void setPluralForm(String pluralForm) {
        this.pluralForm = pluralForm;
    }

    public VerbAspect getVerbAspect() {
        return verbAspect;
    }

    public void setVerbAspect(VerbAspect verbAspect) {
        this.verbAspect = verbAspect;
    }

    public String getAspectPair() {
        return aspectPair;
    }

    public void setAspectPair(String aspectPair) {
        this.aspectPair = aspectPair;
    }

    public VerbConjugation getVerbConjugation() {
        return verbConjugation;
    }

    public void setVerbConjugation(VerbConjugation verbConjugation) {
        this.verbConjugation = verbConjugation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
