package com.pictet.tech.adventure_book.model.dto.request;

import com.pictet.tech.adventure_book.model.enums.SectionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record SectionDTO(
    @NotNull Integer id,
    @NotBlank String text,
    @NotNull SectionType type,
    List<@Valid OptionDTO> options) {

  public SectionDTO {
    options = options == null ? List.of() : List.copyOf(options);
  }
}
