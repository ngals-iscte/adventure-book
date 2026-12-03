package com.pictet.tech.adventure_book.model.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OptionDTO(
    @NotBlank String description, @NotNull Integer gotoId, @Valid ConsequenceDTO consequence) {}
