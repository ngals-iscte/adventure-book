package com.pictet.tech.adventure_book.model.dto.request;

import com.pictet.tech.adventure_book.model.enums.Difficulty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Set;

public record BookImportDTO(
    @NotBlank String title,
    @NotBlank String author,
    Difficulty difficulty,
    Set<String> categories,
    @NotEmpty List<@Valid SectionDTO> sections) {

  public BookImportDTO {
    categories = categories == null ? Set.of() : Set.copyOf(categories);
  }
}
