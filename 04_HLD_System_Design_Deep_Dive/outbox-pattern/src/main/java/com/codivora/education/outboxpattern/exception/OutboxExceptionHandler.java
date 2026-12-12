package com.codivora.education.outboxpattern.exception;

import com.codivora.education.outboxpattern.dto.ErrorResponse;
import com.codivora.education.outboxpattern.dto.ValidationErrorResponse;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class OutboxExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ValidationErrorResponse> handleValidation(
      MethodArgumentNotValidException ex) {
    Map<String, String> fieldErrors =
        ex.getBindingResult().getFieldErrors().stream()
            .collect(
                Collectors.toMap(
                    error -> error.getField(),
                    error ->
                        error.getDefaultMessage() == null
                            ? "invalid value"
                            : error.getDefaultMessage(),
                    (first, second) -> first));
    return ResponseEntity.badRequest()
        .body(new ValidationErrorResponse("VALIDATION_FAILED", fieldErrors));
  }

  @ExceptionHandler(MessageBrokerUnavailableException.class)
  public ResponseEntity<ErrorResponse> handleBrokerDown(MessageBrokerUnavailableException ex) {
    return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
        .body(new ErrorResponse("BROKER_UNAVAILABLE", ex.getMessage()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
    return ResponseEntity.internalServerError()
        .body(new ErrorResponse("INTERNAL_ERROR", "unexpected server error"));
  }
}
