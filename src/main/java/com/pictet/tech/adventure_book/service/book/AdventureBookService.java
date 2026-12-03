package com.pictet.tech.adventure_book.service.book;

import com.pictet.tech.adventure_book.exception.BookNotFoundException;
import com.pictet.tech.adventure_book.exception.InvalidDifficultyException;
import com.pictet.tech.adventure_book.model.dto.request.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.response.BookSummaryDTO;
import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.enums.Difficulty;
import com.pictet.tech.adventure_book.repository.AdventureBookRepository;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AdventureBookService {

  private final AdventureBookRepository adventureBookRepository;
  private final AdventureBookMapper mapper;
  private final AdventureBookValidator validator;

  public List<BookSummaryDTO> getBooks(
      String title, String author, String category, String difficulty) {

    List<AdventureBook> books =
        adventureBookRepository.searchBooks(
            normalize(title),
            normalize(author),
            normalize(category),
            normalizeDifficulty(difficulty));
    return books.stream().map(mapper::mapToSummaryDTO).toList();
  }

  public BookSummaryDTO getBook(UUID bookId) {
    AdventureBook book = findBook(bookId);
    return mapper.mapToSummaryDTO(book);
  }

  @Transactional
  public boolean addCategory(UUID bookId, String category) {
    AdventureBook book = findBook(bookId);
    if (book.addCategory(category.trim().toUpperCase(Locale.ROOT))) {
      adventureBookRepository.save(book);
      return true;
    }
    return false;
  }

  @Transactional
  public boolean removeCategory(UUID bookId, String category) {
    AdventureBook book = findBook(bookId);
    if (book.removeCategory(category.trim().toUpperCase(Locale.ROOT))) {
      adventureBookRepository.save(book);
      return true;
    }
    return false;
  }

  @Transactional
  public void registerBook(BookImportDTO adventureBookDTO) {
    validator.validate(adventureBookDTO);
    AdventureBook adventureBook = mapper.map(adventureBookDTO);
    adventureBookRepository.save(adventureBook);
  }

  private String normalize(String string) {
    return string == null || string.isBlank() ? null : string.trim();
  }

  private Difficulty normalizeDifficulty(String difficulty) {
    return (difficulty == null || difficulty.isBlank()) ? null : getDifficulty(difficulty);
  }

  private Difficulty getDifficulty(String difficulty) {
    try {
      return Difficulty.valueOf(difficulty.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new InvalidDifficultyException("Unknown difficulty: " + difficulty);
    }
  }

  private AdventureBook findBook(UUID bookId) {
    return adventureBookRepository.findById(bookId).orElseThrow(BookNotFoundException::new);
  }
}
