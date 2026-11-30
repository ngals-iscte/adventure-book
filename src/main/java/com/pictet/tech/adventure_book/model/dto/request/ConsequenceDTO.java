package com.pictet.tech.adventure_book.model.dto.request;

import com.pictet.tech.adventure_book.model.enums.ConsequenceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConsequenceDTO(
    @NotNull ConsequenceType type, @NotNull Integer value, @NotBlank String text) {}
