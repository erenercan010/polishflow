package com.polishflow.dto;

import com.polishflow.entity.LearningStatus;
import com.polishflow.entity.ReviewProgress;

/** A card to review: the catalog item plus where the user stands with it. */
public record ReviewCardResponse(CatalogItemResponse item, LearningStatus status, int repetitionCount) {

    public static ReviewCardResponse from(ReviewProgress progress) {
        return new ReviewCardResponse(CatalogItemResponse.from(progress.getCatalogItem()),
                progress.getStatus(), progress.getRepetitionCount());
    }
}
