package com.pictet.tech.adventure_book.model.dto.response;

import com.pictet.tech.adventure_book.model.enums.GameStatus;
import java.util.UUID;

public record GameSessionDTO(
    UUID gameSessionId,
    Integer playerHealth,
    SectionViewDTO currentSection,
    GameStatus status,
    String lastConsequence) {}
