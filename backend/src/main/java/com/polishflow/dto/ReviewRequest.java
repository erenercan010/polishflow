package com.polishflow.dto;

import com.polishflow.entity.ReviewRating;
import jakarta.validation.constraints.NotNull;

public record ReviewRequest(@NotNull(message = "Rating is required") ReviewRating rating) {
}
