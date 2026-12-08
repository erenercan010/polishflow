package com.polishflow.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.polishflow.exception.ErrorCode;

import java.time.Instant;
import java.util.Map;

/**
 * The single JSON shape used for every error the API returns, so the frontend
 * only has to understand one format.
 *
 * @param code        stable identifier the frontend translates for the user
 * @param message     English description for developers
 * @param fieldErrors field name -> message; only present for validation errors
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        ErrorCode code,
        String message,
        String path,
        @JsonInclude(JsonInclude.Include.NON_NULL) Map<String, String> fieldErrors) {

    public static ErrorResponse of(int status, ErrorCode code, String message, String path) {
        return new ErrorResponse(Instant.now(), status, code, message, path, null);
    }
}
