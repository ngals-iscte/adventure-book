package com.pictet.tech.adventure_book.model.dto.response;

import com.pictet.tech.adventure_book.model.enums.Difficulty;
import java.util.Set;
import java.util.UUID;

public record BookSummaryDTO(
    UUID id, String title, String author, Difficulty difficulty, Set<String> categories) {}
