package com.polishflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/** An AI-written explanation of one catalog item, shared by all users. */
@Entity
@Table(name = "ai_explanations")
public class AiExplanation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "catalog_item_id", nullable = false, updatable = false)
    private CatalogItem catalogItem;

    /** The explanation as JSON; see {@link com.polishflow.ai.AiExplanationContent}. */
    @Column(name = "content", nullable = false, updatable = false)
    private String content;

    @Column(name = "model", nullable = false, updatable = false)
    private String model;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by", updatable = false)
    private User requestedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AiExplanation() {
    }

    public AiExplanation(CatalogItem catalogItem, String content, String model, User requestedBy) {
        this.catalogItem = catalogItem;
        this.content = content;
        this.model = model;
        this.requestedBy = requestedBy;
    }

    public Long getId() {
        return id;
    }

    public CatalogItem getCatalogItem() {
        return catalogItem;
    }

    public String getContent() {
        return content;
    }

    public String getModel() {
        return model;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
