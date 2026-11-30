package com.pictet.tech.adventure_book.model.dto.response;

import com.pictet.tech.adventure_book.model.entities.GameSession;
import java.util.List;

public record PlayerSessionsDTO(List<GameSession> gameSessionList) {}
