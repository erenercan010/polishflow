package com.polishflow.dto;

import com.polishflow.entity.CefrLevel;
import jakarta.validation.constraints.NotNull;

public record UpdateLevelRequest(@NotNull(message = "Level is required") CefrLevel cefrLevel) {
}
