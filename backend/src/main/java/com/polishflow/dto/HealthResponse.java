package com.polishflow.dto;

import java.time.Instant;

/**
 * Response body of GET /api/health.
 * A record is an immutable data class: Java generates the constructor and getters.
 */
public record HealthResponse(String status, String database, Instant timestamp) {
}
