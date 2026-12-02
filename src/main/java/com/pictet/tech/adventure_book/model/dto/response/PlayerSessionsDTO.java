package com.pictet.tech.adventure_book.model.dto.response;

import com.pictet.tech.adventure_book.model.entities.GameSession;
import java.util.List;
import java.util.UUID;

public record PlayerSessionsDTO(UUID playerId, List<GameSession> gameSessionList) {}
