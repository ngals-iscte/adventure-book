package com.pictet.tech.adventure_book.controller;

import com.pictet.tech.adventure_book.model.dto.request.BookCategoryDTO;
import com.pictet.tech.adventure_book.model.dto.request.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.response.BookSummaryDTO;
import com.pictet.tech.adventure_book.service.book.AdventureBookService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/adventure/books")
public class AdventureBookController {

  private final AdventureBookService adventureBookService;

  @GetMapping
  public ResponseEntity<List<BookSummaryDTO>> getAdventureBooks(
      @RequestParam(required = false) String title,
      @RequestParam(required = false) String author,
      @RequestParam(required = false) String category,
      @RequestParam(required = false) String difficulty) {
    List<BookSummaryDTO> listOfBooks =
        adventureBookService.getBooks(title, author, category, difficulty);
    return new ResponseEntity<>(listOfBooks, HttpStatus.OK);
  }

  @GetMapping("/{bookId}")
  public ResponseEntity<BookSummaryDTO> getBookById(@PathVariable UUID bookId) {
    BookSummaryDTO dto = adventureBookService.getBook(bookId);
    return new ResponseEntity<>(dto, HttpStatus.OK);
  }

  @PutMapping("/{bookId}/categories")
  public ResponseEntity<String> addCategory(
      @PathVariable UUID bookId, @RequestBody @Valid BookCategoryDTO category) {
    if (adventureBookService.addCategory(bookId, category)) {
      return new ResponseEntity<>("Category successfully added", HttpStatus.CREATED);
    }
    return new ResponseEntity<>("Category already exists", HttpStatus.CONFLICT);
  }

  @DeleteMapping("/{bookId}/categories")
  public ResponseEntity<String> removeCategory(
      @PathVariable UUID bookId, @RequestBody @Valid BookCategoryDTO category) {
    if (adventureBookService.removeCategory(bookId, category)) {
      return new ResponseEntity<>("Category successfully removed", HttpStatus.OK);
    }
    return new ResponseEntity<>("Category don't exists", HttpStatus.NOT_FOUND);
  }

  @PostMapping
  public ResponseEntity<String> registerBook(@RequestBody @Valid BookImportDTO adventureBookDTO) {
    adventureBookService.registerBook(adventureBookDTO);
    return new ResponseEntity<>("Book registered", HttpStatus.CREATED);
  }
}
