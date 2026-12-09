package com.polishflow.dto;

import com.polishflow.entity.LearningStatus;

/** One row of a "group by status" query. */
public record StatusCount(LearningStatus status, long count) {
}
