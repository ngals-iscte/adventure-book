package com.pictet.tech.adventure_book.service.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.pictet.tech.adventure_book.exception.BookNotFoundException;
import com.pictet.tech.adventure_book.exception.InvalidBookException;
import com.pictet.tech.adventure_book.exception.InvalidDifficultyException;
import com.pictet.tech.adventure_book.model.dto.request.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.request.OptionDTO;
import com.pictet.tech.adventure_book.model.dto.request.SectionDTO;
import com.pictet.tech.adventure_book.model.dto.response.BookSummaryDTO;
import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.enums.Difficulty;
import com.pictet.tech.adventure_book.model.enums.SectionType;
import com.pictet.tech.adventure_book.repository.AdventureBookRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdventureBookServiceTest {

  @Mock private AdventureBookRepository repository;

  private AdventureBookService service;

  private static AdventureBook book() {
    AdventureBook book = new AdventureBook();
    book.setId(UUID.randomUUID());
    book.setTitle("The Prisoner");
    return book;
  }

  private static BookImportDTO importOf(SectionDTO... sections) {
    return new BookImportDTO(
        "The Crystal Caverns", "Evelyn Stormrider", Difficulty.EASY, Set.of(), List.of(sections));
  }

  @BeforeEach
  void setUp() {
    service =
        new AdventureBookService(
            repository, new AdventureBookMapper(), new AdventureBookValidator());
  }

  @Test
  void searchFiltersAreTrimmedAndDifficultyIsParsedCaseInsensitively() {
    service.getBooks("  dragon ", " Evelyn ", " horror ", " hard ");

    verify(repository).searchBooks("dragon", "Evelyn", "horror", Difficulty.HARD);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void blankFiltersAreTreatedAsNoFilter(String blank) {
    service.getBooks(blank, blank, blank, blank);

    verify(repository).searchBooks(null, null, null, null);
  }

  @Test
  void unknownDifficultyIsRejectedBeforeTheDatabaseIsQueried() {
    assertThrows(
        InvalidDifficultyException.class, () -> service.getBooks(null, null, null, "impossible"));

    verifyNoInteractions(repository);
  }

  @Test
  void foundBooksAreReturnedAsSummaries() {
    AdventureBook book = book();
    when(repository.searchBooks(null, null, null, null)).thenReturn(List.of(book));

    List<BookSummaryDTO> result = service.getBooks(null, null, null, null);

    assertThat(result).extracting(BookSummaryDTO::title).containsExactly("The Prisoner");
  }

  @Test
  void getBookReturnsSummaryOfTheBook() {
    AdventureBook book = book();
    when(repository.findById(book.getId())).thenReturn(Optional.of(book));

    assertThat(service.getBook(book.getId()).title()).isEqualTo("The Prisoner");
  }

  @Test
  void getBookFailsWhenBookDoesNotExist() {
    UUID id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.empty());

    assertThrows(BookNotFoundException.class, () -> service.getBook(id));
  }

  @Test
  void addCategoryStoresItTrimmedAndUppercasedThenSaves() {
    AdventureBook book = book();
    when(repository.findById(book.getId())).thenReturn(Optional.of(book));

    boolean added = service.addCategory(book.getId(), "  horror ");

    assertThat(added).isTrue();
    assertThat(book.getCategories()).containsExactly("HORROR");
    verify(repository).save(book);
  }

  @Test
  void addingAnExistingCategoryInAnotherCaseReportsFalseAndDoesNotSave() {
    AdventureBook book = book();
    book.addCategory("HORROR");
    when(repository.findById(book.getId())).thenReturn(Optional.of(book));

    boolean added = service.addCategory(book.getId(), "horror");

    assertThat(added).isFalse();
    verify(repository, never()).save(any());
  }

  @Test
  void removeCategoryMatchesRegardlessOfCaseAndSpacesThenSaves() {
    AdventureBook book = book();
    book.addCategory("HORROR");
    when(repository.findById(book.getId())).thenReturn(Optional.of(book));

    boolean removed = service.removeCategory(book.getId(), " Horror ");

    assertThat(removed).isTrue();
    assertThat(book.getCategories()).isEmpty();
    verify(repository).save(book);
  }

  @Test
  void removingACategoryTheBookDoesNotHaveReportsFalseAndDoesNotSave() {
    AdventureBook book = book();
    when(repository.findById(book.getId())).thenReturn(Optional.of(book));

    boolean removed = service.removeCategory(book.getId(), "SCIENCE");

    assertThat(removed).isFalse();
    verify(repository, never()).save(any());
  }

  @Test
  void categoryChangesFailWhenBookDoesNotExist() {
    UUID id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.empty());

    assertThrows(BookNotFoundException.class, () -> service.addCategory(id, "HORROR"));
    assertThrows(BookNotFoundException.class, () -> service.removeCategory(id, "HORROR"));
  }

  @Test
  void validBookIsMappedAndSaved() {
    service.registerBook(
        importOf(
            new SectionDTO(1, "Start", SectionType.BEGIN, List.of(new OptionDTO("Go", 2, null))),
            new SectionDTO(2, "Finish", SectionType.END, List.of())));

    ArgumentCaptor<AdventureBook> saved = ArgumentCaptor.forClass(AdventureBook.class);
    verify(repository).save(saved.capture());
    assertThat(saved.getValue().getTitle()).isEqualTo("The Crystal Caverns");
    assertThat(saved.getValue().getSections()).hasSize(2);
  }

  @Test
  void invalidBookIsRejectedAndNeverSaved() {
    BookImportDTO noEnding =
        importOf(
            new SectionDTO(1, "Start", SectionType.BEGIN, List.of(new OptionDTO("Go", 1, null))));

    assertThrows(InvalidBookException.class, () -> service.registerBook(noEnding));

    verifyNoInteractions(repository);
  }
}
