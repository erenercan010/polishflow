package com.polishflow.entity;

import com.polishflow.tts.SpeechStyle;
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

/** A stored pronunciation: MP3 audio for one text, voice and speed. */
@Entity
@Table(name = "tts_audio")
public class TtsAudio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "cache_key", nullable = false, updatable = false, length = 64, columnDefinition = "CHAR(64)")
    private String cacheKey;

    @Column(name = "voice", nullable = false, updatable = false)
    private String voice;

    @Enumerated(EnumType.STRING)
    @Column(name = "style", nullable = false, updatable = false)
    private SpeechStyle style;

    @Column(name = "text", nullable = false, updatable = false)
    private String text;

    @Column(name = "audio", nullable = false, updatable = false)
    private byte[] audio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by", updatable = false)
    private User requestedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected TtsAudio() {
    }

    public TtsAudio(String cacheKey, String voice, SpeechStyle style, String text, byte[] audio, User requestedBy) {
        this.cacheKey = cacheKey;
        this.voice = voice;
        this.style = style;
        this.text = text;
        this.audio = audio;
        this.requestedBy = requestedBy;
    }

    public String getCacheKey() {
        return cacheKey;
    }

    public byte[] getAudio() {
        return audio;
    }
}
