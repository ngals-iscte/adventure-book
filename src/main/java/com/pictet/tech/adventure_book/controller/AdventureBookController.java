package com.pictet.tech.adventure_book.controller;

import com.pictet.tech.adventure_book.model.dto.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.BookSummaryDTO;
import com.pictet.tech.adventure_book.service.AdventureBookService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/adventure/books")
public class AdventureBookController {

  private AdventureBookService adventureBookService;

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

  @PostMapping
  public ResponseEntity<String> registerBook(@RequestBody BookImportDTO adventureBookDTO) {
    adventureBookService.saveBook(adventureBookDTO);
    return new ResponseEntity<>("Book registered", HttpStatus.OK);
  }
}
