package com.example.movie_web.execption;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global REST exception handling.
 *
 * Purpose:
 * - Convert common backend exceptions into clean JSON responses for the frontend.
 * - Log unexpected server-side failures clearly in the backend console.
 * - Help debugging during development by exposing exception type/message/path in the JSON response.
 *
 * Current behavior:
 * - Bad JSON -> 400 Bad Request
 * - Validation errors -> 400 Bad Request
 * - Illegal argument / bad request input -> 400 Bad Request
 * - Entity not found -> 404 Not Found
 * - Any unexpected exception -> 500 Internal Server Error
 *
 * Notes:
 * - The generic Exception handler is especially useful right now for debugging browse/search failures.
 * - It logs the full stack trace using SLF4J and returns a structured JSON body.
 * - Later, you can replace some RuntimeException usage with custom exceptions for cleaner status mapping.
 *
 * Example error response shape:
 * {
 *   "timestamp": "2026-03-21T12:00:00Z",
 *   "status": 500,
 *   "error": "Internal Server Error",
 *   "exception": "org.hibernate.SomeException",
 *   "message": "...",
 *   "path": "/api/v1/movies/by-genre/1"
 * }
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles invalid JSON request bodies (malformed JSON).
     *
     * Example:
     * - missing commas
     * - wrong quotes
     * - wrong structure
     *
     * Return:
     * - 400 Bad Request
     * - JSON response with error details
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorBody> badJson(HttpMessageNotReadableException ex, HttpServletRequest request) {
        String message = ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage()
                : ex.getMessage();

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                ex.getClass().getName(),
                "JSON parse error: " + message,
                request.getRequestURI()
        );
    }

    /**
     * Handles bean validation failures (@Valid).
     *
     * Example:
     * - missing required field
     * - blank value
     * - invalid email format
     * - invalid request body content
     *
     * Return:
     * - 400 Bad Request
     * - JSON response with a readable validation summary
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));

        if (details.isBlank()) {
            details = "Validation failed";
        }

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                ex.getClass().getName(),
                "Validation failed: " + details,
                request.getRequestURI()
        );
    }

    /**
     * Handles illegal argument / invalid parameter problems.
     *
     * Example:
     * - invalid firstChar input
     * - negative page size
     * - unsupported sort field
     *
     * Return:
     * - 400 Bad Request
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorBody> illegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                ex.getClass().getName(),
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    /**
     * Handles "entity not found" situations.
     *
     * Example:
     * - movie not found
     * - star not found
     * - requested database record does not exist
     *
     * Return:
     * - 404 Not Found
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorBody> entityNotFound(EntityNotFoundException ex, HttpServletRequest request) {
        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                "Not Found",
                ex.getClass().getName(),
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    /**
     * Handles all unexpected exceptions not matched by more specific handlers.
     *
     * Purpose:
     * - Prevent raw stack traces from being sent to the frontend
     * - Log the real backend error in the server console
     * - Return structured JSON that helps debugging
     *
     * Important:
     * - This is the main handler that helps diagnose current 500 errors.
     * - The full stack trace is logged with log.error(..., ex).
     *
     * Return:
     * - 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> handleException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception for {} {}", request.getMethod(), request.getRequestURI(), ex);

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                ex.getClass().getName(),
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    /**
     * Small helper method to keep response creation consistent across handlers.
     *
     * Why this helper exists:
     * - Avoid repeating the same ResponseEntity/body creation logic
     * - Keep all error responses in the same JSON shape
     * - Make the handler methods shorter and easier to read
     */
    private ResponseEntity<ErrorBody> buildErrorResponse(
            HttpStatus status,
            String error,
            String exception,
            String message,
            String path
    ) {
        return ResponseEntity.status(status).body(
                new ErrorBody(
                        Instant.now().toString(),
                        status.value(),
                        error,
                        exception,
                        message,
                        path
                )
        );
    }

    /**
     * Standard JSON error response body.
     *
     * Fields:
     * - timestamp: when the error response was created
     * - status: HTTP status code
     * - error: HTTP status text
     * - exception: backend exception class name
     * - message: readable message
     * - path: request path that failed
     */
    public record ErrorBody(
            String timestamp,
            int status,
            String error,
            String exception,
            String message,
            String path
    ) {}
}