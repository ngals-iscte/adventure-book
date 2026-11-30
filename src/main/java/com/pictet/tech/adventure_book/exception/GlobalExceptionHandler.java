package com.pictet.tech.adventure_book.exception;

import com.pictet.tech.adventure_book.model.dto.ErrorResponseDTO;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(InvalidBookException.class)
  public ResponseEntity<ErrorResponseDTO> handleInvalidBook(InvalidBookException ex) {
    return build(ex.getErrors(), HttpStatus.BAD_REQUEST.value());
  }

  private ResponseEntity<ErrorResponseDTO> build(List<String> details, int statusCode) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new ErrorResponseDTO(statusCode, "Invalid book", details));
  }
}
