package com.pictet.tech.adventure_book.service;

import com.pictet.tech.adventure_book.model.dto.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.BookSummaryDTO;
import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.enums.Difficulty;
import com.pictet.tech.adventure_book.repository.AdventureBookRepository;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AdventureBookService {

  private AdventureBookRepository adventureBookRepository;
  private AdventureBookMapper adventureBookMapper;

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
                book.getTitle(), book.getAuthor(), book.getDifficulty(), book.getCategories()))
        .toList();
  }

  public void saveBook(BookImportDTO adventureBookDTO) {
    AdventureBook adventureBook = adventureBookMapper.mapper(adventureBookDTO);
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
