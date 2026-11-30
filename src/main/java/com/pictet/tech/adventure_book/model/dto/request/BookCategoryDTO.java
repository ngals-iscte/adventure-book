package com.pictet.tech.adventure_book.model.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record BookCategoryDTO(@Valid UUID id, @NotBlank String category) {}
