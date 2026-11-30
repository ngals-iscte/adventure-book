package com.pictet.tech.adventure_book.model.dto.request;

import jakarta.validation.constraints.NotBlank;

public record PlayerRegisterDTO(@NotBlank String username) {}
