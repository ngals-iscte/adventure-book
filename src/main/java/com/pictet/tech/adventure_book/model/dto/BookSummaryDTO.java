package com.pictet.tech.adventure_book.model.dto;

import com.pictet.tech.adventure_book.model.enums.Difficulty;
import java.util.Set;

public record BookSummaryDTO(
    String title, String author, Difficulty difficulty, Set<String> categories) {}
