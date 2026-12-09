package com.polishflow.dto;

import com.polishflow.entity.CefrLevel;

/** One row of a "group by level" query. */
public record LevelCount(CefrLevel level, long count) {
}
