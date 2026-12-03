package com.pictet.tech.adventure_book.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.pictet.tech.adventure_book.model.dto.response.ErrorResponseDTO;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {

  private static final GlobalExceptionHandler HANDLER = new GlobalExceptionHandler();

  static Stream<Arguments> handlersDrivenByExceptionMessage() {
    return Stream.of(
        row(
            "invalid move -> 409",
            m -> HANDLER.handleInvalidMoveException(new InvalidMoveException(m)),
            HttpStatus.CONFLICT,
            "boom"),
        row(
            "illegal status change -> 409",
            m -> HANDLER.handleGameStatusChangeException(new GameStatusChangeException(m)),
            HttpStatus.CONFLICT,
            "boom"),
        row(
            "session not found -> 404",
            m -> HANDLER.handleGameSessionNotFoundException(new GameSessionNotFoundException(m)),
            HttpStatus.NOT_FOUND,
            "boom"),
        row(
            "section not found -> 404",
            m -> HANDLER.handleSectionNotFoundException(new SectionNotFoundException(m)),
            HttpStatus.NOT_FOUND,
            "boom"),
        row(
            "invalid difficulty -> 400",
            m -> HANDLER.handleInvalidDifficultyException(new InvalidDifficultyException(m)),
            HttpStatus.BAD_REQUEST,
            "Invalid difficulty"));
  }

  private static Arguments row(
      String name,
      Function<String, ResponseEntity<ErrorResponseDTO>> handle,
      HttpStatus status,
      String summary) {
    return arguments(name, handle, status, summary);
  }

  @Test
  void invalidBookReturnsBadRequestListingEveryValidationError() {
    List<String> errors =
        List.of("Duplicate section id 20", "Book must have at least one END section");

    ResponseEntity<ErrorResponseDTO> response =
        HANDLER.handleInvalidBook(new InvalidBookException(errors));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isEqualTo(new ErrorResponseDTO(400, "Invalid book", errors));
  }

  @Test
  void bookNotFound_ReturnsNotFoundEvenWhenTheExceptionCarriesNoMessage() {
    ResponseEntity<ErrorResponseDTO> response =
        HANDLER.handleBookNotFound(new BookNotFoundException());

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(response.getBody().message()).isEqualTo("Book not found");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("handlersDrivenByExceptionMessage")
  void mapsExceptionToExpectedStatusAndPropagatesItsMessage(
      String caseName,
      Function<String, ResponseEntity<ErrorResponseDTO>> handle,
      HttpStatus expectedStatus,
      String expectedSummary) {

    ResponseEntity<ErrorResponseDTO> response = handle.apply("boom");

    assertThat(response.getStatusCode()).isEqualTo(expectedStatus);
    assertThat(response.getBody())
        .isEqualTo(new ErrorResponseDTO(expectedStatus.value(), expectedSummary, List.of("boom")));
  }
}
