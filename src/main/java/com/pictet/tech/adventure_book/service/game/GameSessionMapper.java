package com.pictet.tech.adventure_book.service.game;

import com.pictet.tech.adventure_book.model.dto.response.GameSessionDTO;
import com.pictet.tech.adventure_book.model.dto.response.GameSessionSummaryDTO;
import com.pictet.tech.adventure_book.model.dto.response.OptionViewDTO;
import com.pictet.tech.adventure_book.model.dto.response.SectionViewDTO;
import com.pictet.tech.adventure_book.model.entities.GameSession;
import com.pictet.tech.adventure_book.model.entities.Section;
import org.springframework.stereotype.Component;

@Component
public class GameSessionMapper {

  public GameSessionDTO map(GameSession gameSession, Section section, String lastConsequence) {
    return new GameSessionDTO(
        gameSession.getId(),
        gameSession.getPlayerHealth(),
        mapSection(section),
        gameSession.getGameStatus(),
        lastConsequence);
  }

  public GameSessionSummaryDTO mapSummary(GameSession gameSession) {
    return new GameSessionSummaryDTO(
        gameSession.getId(),
        gameSession.getBook().getTitle(),
        gameSession.getGameStatus(),
        gameSession.getPlayerHealth());
  }

  private SectionViewDTO mapSection(Section section) {
    return new SectionViewDTO(
        section.getNumber(),
        section.getText(),
        section.getOptions().stream()
            .map(o -> new OptionViewDTO(o.getDescription(), o.getGotoId()))
            .toList());
  }
}
