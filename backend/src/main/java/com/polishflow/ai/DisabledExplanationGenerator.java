package com.polishflow.ai;

import com.polishflow.entity.CatalogItem;
import com.polishflow.exception.AiDisabledException;

/** Used when no API key is set: AI features are switched off, nothing else changes. */
public class DisabledExplanationGenerator implements ExplanationGenerator {

    @Override
    public boolean isEnabled() {
        return false;
    }

    @Override
    public String model() {
        return "none";
    }

    @Override
    public AiExplanationContent generate(CatalogItem item) {
        throw new AiDisabledException();
    }
}
