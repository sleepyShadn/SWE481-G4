package com.example.movie_web.execption;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<?> badJson(HttpMessageNotReadableException ex) {
    return ResponseEntity.badRequest().body(new Msg("JSON parse error: " + ex.getMostSpecificCause().getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> validation(MethodArgumentNotValidException ex) {
    return ResponseEntity.badRequest().body(new Msg("Validation failed: " + ex.getBindingResult().toString()));
  }

  public record Msg(String message) {}
}
