package com.example.movie_web.exception;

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
import java.util.stream.Collectors;

/**
 * Global exception handler for all REST endpoints in the application.
 *
 * Main responsibilities:
 * - Convert backend exceptions into clean JSON responses
 * - Return proper HTTP status codes for common failure cases
 * - Log unexpected server-side exceptions for debugging
 *
 * Common handled scenarios:
 * - Invalid JSON request bodies
 * - Validation failures from @Valid
 * - Illegal argument / bad request input
 * - Missing entities
 * - Authentication and authorization-related runtime failures
 * - Unexpected server errors
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Logger used to record unexpected backend failures.
     */
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles malformed JSON or unreadable request body errors.
     *
     * Example:
     * - Invalid JSON syntax
     * - Wrong value type in JSON body
     *
     * @param ex thrown parsing exception
     * @param request current HTTP request
     * @return 400 Bad Request with structured JSON error body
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
     * Handles bean validation failures triggered by @Valid.
     *
     * Example:
     * - Missing required fields
     * - Invalid email format
     * - Blank values for required properties
     *
     * @param ex validation exception
     * @param request current HTTP request
     * @return 400 Bad Request with readable validation details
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
     * Handles invalid argument problems coming from service or controller logic.
     *
     * Example:
     * - Unsupported sort field
     * - Invalid parameter value
     * - Bad manual input that should map to 400
     *
     * @param ex illegal argument exception
     * @param request current HTTP request
     * @return 400 Bad Request response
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
     * Handles cases where a requested entity does not exist.
     *
     * Example:
     * - Movie not found
     * - Star not found
     * - Database row not found by ID
     *
     * @param ex entity not found exception
     * @param request current HTTP request
     * @return 404 Not Found response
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
     * Handles runtime exceptions used by the application for common auth and
     * request-flow failures.
     *
     * Special mappings:
     * - "Invalid email or password" -> 401 Unauthorized
     * - "Not authenticated" -> 401 Unauthorized
     * - "Invalid Authorization header" -> 400 Bad Request
     *
     * Any other RuntimeException falls back to 500 and is logged.
     *
     * @param ex runtime exception
     * @param request current HTTP request
     * @return mapped HTTP response with structured JSON body
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorBody> runtime(RuntimeException ex, HttpServletRequest request) {
        String msg = ex.getMessage() == null ? "Request failed" : ex.getMessage();

        // Authentication-related failures should return 401
        if ("Invalid email or password".equals(msg) || "Not authenticated".equals(msg)) {
            return buildErrorResponse(
                    HttpStatus.UNAUTHORIZED,
                    "Unauthorized",
                    ex.getClass().getName(),
                    msg,
                    request.getRequestURI()
            );
        }

        // Malformed auth header is a client-side request problem
        if ("Invalid Authorization header".equals(msg)) {
            return buildErrorResponse(
                    HttpStatus.BAD_REQUEST,
                    "Bad Request",
                    ex.getClass().getName(),
                    msg,
                    request.getRequestURI()
            );
        }

        // Unexpected runtime exceptions are logged and returned as 500
        log.error("Unhandled runtime exception for {} {}", request.getMethod(), request.getRequestURI(), ex);

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                ex.getClass().getName(),
                msg,
                request.getRequestURI()
        );
    }

    /**
     * Final fallback handler for all other uncaught exceptions.
     *
     * Purpose:
     * - Prevent raw stack traces from leaking to the frontend
     * - Return a consistent JSON error shape
     * - Log the full exception for backend debugging
     *
     * @param ex generic exception
     * @param request current HTTP request
     * @return 500 Internal Server Error response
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
     * Helper method for building all JSON error responses in one consistent shape.
     *
     * @param status HTTP status to return
     * @param error short HTTP error text
     * @param exception backend exception class name
     * @param message readable error message
     * @param path request path that failed
     * @return ResponseEntity containing a structured error body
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
     * Standard JSON error body returned by the API.
     *
     * Fields:
     * - timestamp: when the error happened
     * - status: HTTP status code
     * - error: HTTP status text
     * - exception: backend exception class name
     * - message: readable explanation
     * - path: endpoint path that failed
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