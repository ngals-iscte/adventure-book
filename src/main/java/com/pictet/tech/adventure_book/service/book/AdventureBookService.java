package com.pictet.tech.adventure_book.service.book;

import com.pictet.tech.adventure_book.exception.BookNotFoundException;
import com.pictet.tech.adventure_book.model.dto.request.BookCategoryDTO;
import com.pictet.tech.adventure_book.model.dto.request.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.response.BookSummaryDTO;
import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.enums.Difficulty;
import com.pictet.tech.adventure_book.repository.AdventureBookRepository;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AdventureBookService {

  private AdventureBookRepository adventureBookRepository;
  private AdventureBookMapper mapper;
  private AdventureBookValidator validator;

  public List<BookSummaryDTO> getBooks(
      String title, String author, String category, String difficulty) {

    List<AdventureBook> books =
        adventureBookRepository.searchBooks(
            normalize(title),
            normalize(author),
            normalize(category),
            normalizeDifficulty(difficulty));
    return books.stream()
        .map(book ->
            new BookSummaryDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getDifficulty(),
                book.getCategories()))
        .toList();
  }

  public BookSummaryDTO getBook(UUID bookId) {
    try {
      return mapper.mapToSummaryDTO(adventureBookRepository.getAdventureBookById(bookId));
    } catch (Exception _) {
      throw new BookNotFoundException();
    }
  }

  public boolean addCategory(BookCategoryDTO categoryDTO) {
    try {
      AdventureBook book = adventureBookRepository.getAdventureBookById(categoryDTO.id());
      if (book.addCategory(categoryDTO.category().trim().toUpperCase(Locale.ROOT))) {
        adventureBookRepository.save(book);
        return true;
      }
      return false;
    } catch (Exception _) {
      throw new BookNotFoundException();
    }
  }

  public boolean removeCategory(BookCategoryDTO categoryDTO) {
    try {
      AdventureBook book = adventureBookRepository.getAdventureBookById(categoryDTO.id());
      if (book.removeCategory(categoryDTO.category().toUpperCase(Locale.ROOT))) {
        adventureBookRepository.save(book);
        return true;
      }
      return false;
    } catch (Exception _) {
      throw new BookNotFoundException();
    }
  }

  public void registerBook(BookImportDTO adventureBookDTO) {
    validator.validate(adventureBookDTO);
    AdventureBook adventureBook = mapper.map(adventureBookDTO);
    adventureBookRepository.save(adventureBook);
  }

  private String normalize(String string) {
    return string == null || string.isBlank() ? null : string.trim();
  }

  private Difficulty normalizeDifficulty(String difficulty) {
    return (difficulty == null || difficulty.isBlank())
        ? null
        : Difficulty.valueOf(difficulty.trim().toUpperCase());
  }
}
