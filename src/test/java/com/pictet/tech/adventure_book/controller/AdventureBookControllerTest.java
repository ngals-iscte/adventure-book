package com.pictet.tech.adventure_book.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pictet.tech.adventure_book.model.dto.request.BookImportDTO;
import com.pictet.tech.adventure_book.service.book.AdventureBookService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdventureBookController.class)
class AdventureBookControllerTest {

  private static final String VALID_BOOK =
      """
      {"title":"The Prisoner","author":"Daniel El Fuego","difficulty":"EASY",
       "sections":[{"id":1,"text":"A cell","type":"BEGIN","options":[]}]}
      """;
  private final UUID bookId = UUID.randomUUID();
  @Autowired private MockMvc mvc;
  @MockitoBean private AdventureBookService service;

  @Test
  void listWithoutFiltersPassesNullsToTheService() throws Exception {
    when(service.getBooks(null, null, null, null)).thenReturn(List.of());

    mvc.perform(get("/api/adventure/books"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isEmpty());
  }

  @Test
  void listPassesEveryFilterThroughUntouched() throws Exception {
    mvc.perform(
            get("/api/adventure/books")
                .param("title", "dragon")
                .param("author", "Evelyn")
                .param("category", "horror")
                .param("difficulty", "hard"))
        .andExpect(status().isOk());

    verify(service).getBooks("dragon", "Evelyn", "horror", "hard");
  }

  @ParameterizedTest
  @CsvSource({"true,201", "false,409"})
  void addCategoryMapsTheServiceResultToCreatedOrConflict(boolean added, int expectedStatus)
      throws Exception {
    when(service.addCategory(bookId, "horror")).thenReturn(added);

    mvc.perform(put("/api/adventure/books/{id}/categories/horror", bookId))
        .andExpect(status().is(expectedStatus));
  }

  @ParameterizedTest
  @CsvSource({"true,200", "false,404"})
  void removeCategoryMapsTheServiceResultToOkOrNotFound(boolean removed, int expectedStatus)
      throws Exception {
    when(service.removeCategory(bookId, "horror")).thenReturn(removed);

    mvc.perform(delete("/api/adventure/books/{id}/categories/horror", bookId))
        .andExpect(status().is(expectedStatus));
  }

  @Test
  void registeringAValidBookReturnsCreated() throws Exception {
    mvc.perform(
            post("/api/adventure/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BOOK))
        .andExpect(status().isCreated());

    verify(service).registerBook(any(BookImportDTO.class));
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"title\":\"T\",\"author\":\"A\",\"sections\":[]}"})
  void registeringAnInvalidBodyIsRejectedBeforeReachingTheService(String body) throws Exception {
    mvc.perform(post("/api/adventure/books").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }
}
