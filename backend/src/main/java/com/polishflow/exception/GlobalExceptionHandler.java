package com.polishflow.exception;

import com.polishflow.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns exceptions from any controller into an {@link ErrorResponse}.
 * Controllers and services just throw; they never build error JSON themselves.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** A request body failed its @Valid checks. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            // Keep the first message if a field has several problems.
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ErrorResponse body = new ErrorResponse(Instant.now(), HttpStatus.BAD_REQUEST.value(),
                ErrorCode.VALIDATION_FAILED, "Validation failed", request.getRequestURI(), fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    /** The request body is missing or is not valid JSON. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.MALFORMED_REQUEST,
                "Request body is missing or malformed", request);
    }

    /** A URL or query parameter has the wrong type, e.g. ?category=BANANA or /vocabulary/abc. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                            HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.MALFORMED_REQUEST,
                "Invalid value for parameter '" + ex.getName() + "'", request);
    }

    /** A query parameter is missing or breaks its constraint, e.g. an empty or too long ?text=. */
    @ExceptionHandler({MissingServletRequestParameterException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ErrorResponse> handleInvalidParameter(HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_FAILED, "Invalid request parameter", request);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex,
                                                                  HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_CREDENTIALS, ex.getMessage(), request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex,
                                                        HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(LevelNotSelectedException.class)
    public ResponseEntity<ErrorResponse> handleLevelNotSelected(LevelNotSelectedException ex,
                                                                HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.LEVEL_NOT_SELECTED, ex.getMessage(), request);
    }

    @ExceptionHandler(ReviewNotDueException.class)
    public ResponseEntity<ErrorResponse> handleReviewNotDue(ReviewNotDueException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.REVIEW_NOT_DUE, ex.getMessage(), request);
    }

    @ExceptionHandler(NotEnoughWordsException.class)
    public ResponseEntity<ErrorResponse> handleNotEnoughWords(NotEnoughWordsException ex,
                                                              HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.NOT_ENOUGH_WORDS, ex.getMessage(), request);
    }

    /** No controller is mapped to the requested URL. */
    @ExceptionHandler(AiDisabledException.class)
    public ResponseEntity<ErrorResponse> handleAiDisabled(AiDisabledException ex, HttpServletRequest request) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.AI_DISABLED, ex.getMessage(), request);
    }

    @ExceptionHandler(AiUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleAiUnavailable(AiUnavailableException ex, HttpServletRequest request) {
        // The cause was already logged where it happened; the client gets no details.
        return build(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.AI_UNAVAILABLE, ex.getMessage(), request);
    }

    @ExceptionHandler(AiLimitReachedException.class)
    public ResponseEntity<ErrorResponse> handleAiLimit(AiLimitReachedException ex, HttpServletRequest request) {
        return build(HttpStatus.TOO_MANY_REQUESTS, ErrorCode.AI_LIMIT_REACHED, ex.getMessage(), request);
    }

    @ExceptionHandler(TtsDisabledException.class)
    public ResponseEntity<ErrorResponse> handleTtsDisabled(TtsDisabledException ex, HttpServletRequest request) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.TTS_DISABLED, ex.getMessage(), request);
    }

    @ExceptionHandler(TtsUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleTtsUnavailable(TtsUnavailableException ex, HttpServletRequest request) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.TTS_UNAVAILABLE, ex.getMessage(), request);
    }

    @ExceptionHandler(TtsLimitReachedException.class)
    public ResponseEntity<ErrorResponse> handleTtsLimit(TtsLimitReachedException ex, HttpServletRequest request) {
        return build(HttpStatus.TOO_MANY_REQUESTS, ErrorCode.TTS_LIMIT_REACHED, ex.getMessage(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleUnknownPath(HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Resource not found", request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpServletRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, ErrorCode.METHOD_NOT_ALLOWED,
                "HTTP method not supported for this URL", request);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException ex,
                                                         HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getCode(), ex.getMessage(), request);
    }

    /**
     * A database constraint rejected the write. Services check for duplicates
     * first, but two requests at the same moment can both pass that check; the
     * unique index is what finally stops the second one.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.CONFLICT,
                "The request conflicts with existing data", request);
    }

    /**
     * Anything unexpected. The details go to the server log only: exception
     * messages can contain SQL or file paths that clients must not see.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR,
                "An unexpected error occurred", request);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, ErrorCode code, String message,
                                                HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.value(), code, message, request.getRequestURI()));
    }
}
