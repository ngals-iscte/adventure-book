package com.pictet.tech.adventure_book.model.dto.response;

import java.util.List;
import java.util.UUID;

public record PlayerSessionsDTO(UUID playerId, List<GameSessionSummaryDTO> gameSessionList) {}
