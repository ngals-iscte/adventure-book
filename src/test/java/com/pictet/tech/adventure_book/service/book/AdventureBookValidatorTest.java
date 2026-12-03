package com.pictet.tech.adventure_book.service.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.pictet.tech.adventure_book.exception.InvalidBookException;
import com.pictet.tech.adventure_book.model.dto.request.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.request.OptionDTO;
import com.pictet.tech.adventure_book.model.dto.request.SectionDTO;
import com.pictet.tech.adventure_book.model.enums.Difficulty;
import com.pictet.tech.adventure_book.model.enums.SectionType;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AdventureBookValidatorTest {

  private final AdventureBookValidator validator = new AdventureBookValidator();

  static Stream<Arguments> validBooks() {
    return Stream.of(
        arguments(
            "smallest valid book: one BEGIN leading to one END",
            List.of(section(1, SectionType.BEGIN, 2), section(2, SectionType.END))),
        arguments(
            "cycles, forward references and several ENDs are allowed",
            List.of(
                section(1, SectionType.BEGIN, 20, 800),
                section(20, SectionType.NODE, 1, 800),
                section(800, SectionType.END),
                section(1000, SectionType.END))),
        arguments(
            "a section nobody links to is not rejected",
            List.of(
                section(1, SectionType.BEGIN, 2),
                section(2, SectionType.END),
                section(3, SectionType.END))));
  }

  static Stream<Arguments> booksBreakingOneRule() {
    return Stream.of(
        arguments(
            "duplicate section id",
            List.of(
                section(1, SectionType.BEGIN, 2),
                section(2, SectionType.END),
                section(2, SectionType.END)),
            "Duplicate section id 2"),
        arguments(
            "no BEGIN section",
            List.of(section(1, SectionType.NODE, 2), section(2, SectionType.END)),
            "Book must have exactly one BEGIN section, found 0"),
        arguments(
            "more than one BEGIN section",
            List.of(
                section(1, SectionType.BEGIN, 3),
                section(2, SectionType.BEGIN, 3),
                section(3, SectionType.END)),
            "Book must have exactly one BEGIN section, found 2"),
        arguments(
            "no END section",
            List.of(section(1, SectionType.BEGIN, 2), section(2, SectionType.NODE, 1)),
            "Book must have at least one END section"),
        arguments(
            "NODE without options is a dead end",
            List.of(
                section(1, SectionType.BEGIN, 2, 3),
                section(2, SectionType.NODE),
                section(3, SectionType.END)),
            "Section 2 is not an END but has no options"),
        arguments(
            "BEGIN without options is a dead end too",
            List.of(section(1, SectionType.BEGIN), section(2, SectionType.END)),
            "Section 1 is not an END but has no options"),
        arguments(
            "option pointing to a section that does not exist",
            List.of(section(1, SectionType.BEGIN, 99), section(2, SectionType.END)),
            "Section 1 points to unknown section 99"));
  }

  private static BookImportDTO book(List<SectionDTO> sections) {
    return new BookImportDTO("Title", "Author", Difficulty.EASY, Set.of(), sections);
  }

  private static SectionDTO section(int id, SectionType type, int... gotoIds) {
    List<OptionDTO> options =
        Arrays.stream(gotoIds).mapToObj(g -> new OptionDTO("go to " + g, g, null)).toList();
    return new SectionDTO(id, "text " + id, type, options);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("validBooks")
  void acceptsBooksThatSatisfyEveryRule(String caseName, List<SectionDTO> sections) {
    assertDoesNotThrow(() -> validator.validate(book(sections)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("booksBreakingOneRule")
  void rejectsBookBreakingASingleRule(
      String caseName, List<SectionDTO> sections, String expectedError) {

    InvalidBookException ex =
        assertThrows(InvalidBookException.class, () -> validator.validate(book(sections)));

    assertThat(ex.getErrors()).containsExactly(expectedError);
  }

  @Test
  void reportsEveryViolationInASingleException() {
    List<SectionDTO> sections =
        List.of(section(1, SectionType.BEGIN, 99), section(1, SectionType.NODE));

    InvalidBookException ex =
        assertThrows(InvalidBookException.class, () -> validator.validate(book(sections)));

    assertThat(ex.getErrors())
        .containsExactlyInAnyOrder(
            "Duplicate section id 1",
            "Book must have at least one END section",
            "Section 1 points to unknown section 99",
            "Section 1 is not an END but has no options");
  }

  @Test
  void bookWithoutSectionsFailsTheBeginAndEndRules() {
    InvalidBookException ex =
        assertThrows(InvalidBookException.class, () -> validator.validate(book(List.of())));

    assertThat(ex.getErrors())
        .containsExactlyInAnyOrder(
            "Book must have exactly one BEGIN section, found 0",
            "Book must have at least one END section");
  }
}
