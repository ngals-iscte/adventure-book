package com.pictet.tech.adventure_book.exception;

import com.pictet.tech.adventure_book.model.dto.response.ErrorResponseDTO;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(InvalidBookException.class)
  public ResponseEntity<ErrorResponseDTO> handleInvalidBook(InvalidBookException ex) {
    return build(HttpStatus.BAD_REQUEST, "Invalid book", ex.getErrors());
  }

  @ExceptionHandler(BookNotFoundException.class)
  public ResponseEntity<ErrorResponseDTO> handleBookNotFound(BookNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, "Book not found", List.of(ex.getMessage()));
  }

  @ExceptionHandler(InvalidMoveException.class)
  public ResponseEntity<ErrorResponseDTO> handleInvalidMoveException(InvalidMoveException ex) {
    return build(HttpStatus.CONFLICT, ex.getMessage(), List.of(ex.getMessage()));
  }

  @ExceptionHandler(GameStatusChangeException.class)
  public ResponseEntity<ErrorResponseDTO> handleGameStatusChangeException(
      GameStatusChangeException ex) {
    return build(HttpStatus.CONFLICT, ex.getMessage(), List.of(ex.getMessage()));
  }

  @ExceptionHandler(GameSessionNotFoundException.class)
  public ResponseEntity<ErrorResponseDTO> handleGameSessionNotFoundException(
      GameSessionNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), List.of(ex.getMessage()));
  }

  @ExceptionHandler(SectionNotFoundException.class)
  public ResponseEntity<ErrorResponseDTO> handleSectionNotFoundException(
      SectionNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), List.of(ex.getMessage()));
  }

  @ExceptionHandler(InvalidDifficultyException.class)
  public ResponseEntity<ErrorResponseDTO> handleInvalidDifficultyException(
      InvalidDifficultyException ex) {
    return build(HttpStatus.BAD_REQUEST, "Invalid difficulty", List.of(ex.getMessage()));
  }

  private ResponseEntity<ErrorResponseDTO> build(
      HttpStatus httpStatus, String message, List<String> details) {
    return ResponseEntity.status(httpStatus)
        .body(new ErrorResponseDTO(httpStatus.value(), message, details));
  }
}
