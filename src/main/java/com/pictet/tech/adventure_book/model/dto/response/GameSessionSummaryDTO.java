package com.pictet.tech.adventure_book.model.dto.response;

import com.pictet.tech.adventure_book.model.enums.GameStatus;
import java.util.UUID;

public record GameSessionSummaryDTO(
    UUID sessionId, String bookTitle, GameStatus status, Integer playerHealth) {}
