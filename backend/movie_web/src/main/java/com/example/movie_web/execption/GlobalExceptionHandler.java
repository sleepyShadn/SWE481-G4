package com.example.movie_web.execption;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

/**
 * Global REST exception handling.
 *
 * Purpose:
 * - Convert common exceptions into clean JSON responses for the frontend.
 *
 * Current behavior:
 * - Bad JSON -> 400
 * - Validation errors -> 400
 *
 * TODO:
 * - Add RuntimeException handler to map "Invalid credentials" and "Not authenticated" to 401
 *   instead of returning 500 by default.
 * - Replace generic RuntimeException usage with custom exceptions later.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * Handles invalid JSON request bodies (malformed JSON).
   * Example: missing commas, wrong quotes, etc.
   */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<?> badJson(HttpMessageNotReadableException ex) {
    return ResponseEntity.badRequest().body(
        new Msg("JSON parse error: " + ex.getMostSpecificCause().getMessage())
    );
  }

  /**
   * Handles bean validation failures (@Valid).
   * Example: email missing, password blank, invalid email format, etc.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> validation(MethodArgumentNotValidException ex) {
    return ResponseEntity.badRequest().body(
        new Msg("Validation failed: " + ex.getBindingResult().toString())
    );
  }

  // TODO: Uncomment/add this to return correct status codes for auth errors




  /**
   * Simple JSON response body.
   */
  public record Msg(String message) {}
}
