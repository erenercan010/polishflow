package com.polishflow.ai;

import com.polishflow.entity.CatalogItem;

/** Writes an extra explanation for a catalog item. Implemented by an AI model. */
public interface ExplanationGenerator {

    /** False when no AI service is configured; the app then works without AI. */
    boolean isEnabled();

    /** The model name stored with each explanation. */
    String model();

    /**
     * @param item a catalog item with its lesson and topic loaded
     * @throws com.polishflow.exception.AiUnavailableException when the service fails or declines
     */
    AiExplanationContent generate(CatalogItem item);
}
