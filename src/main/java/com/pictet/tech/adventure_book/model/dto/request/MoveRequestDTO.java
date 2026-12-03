package com.pictet.tech.adventure_book.model.dto.request;

import jakarta.validation.constraints.NotNull;

public record MoveRequestDTO(@NotNull Integer gotoId) {}
