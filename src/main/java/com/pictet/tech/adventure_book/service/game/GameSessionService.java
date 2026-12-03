package com.pictet.tech.adventure_book.service.game;

import static com.pictet.tech.adventure_book.utils.Constants.MAX_HEALTH;

import com.pictet.tech.adventure_book.exception.BookNotFoundException;
import com.pictet.tech.adventure_book.exception.GameSessionNotFoundException;
import com.pictet.tech.adventure_book.exception.GameStatusChangeException;
import com.pictet.tech.adventure_book.exception.InvalidBookException;
import com.pictet.tech.adventure_book.exception.InvalidMoveException;
import com.pictet.tech.adventure_book.exception.SectionNotFoundException;
import com.pictet.tech.adventure_book.model.dto.request.GameStartDTO;
import com.pictet.tech.adventure_book.model.dto.request.MoveRequestDTO;
import com.pictet.tech.adventure_book.model.dto.response.GameSessionDTO;
import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.entities.Consequence;
import com.pictet.tech.adventure_book.model.entities.GameSession;
import com.pictet.tech.adventure_book.model.entities.Option;
import com.pictet.tech.adventure_book.model.entities.Player;
import com.pictet.tech.adventure_book.model.entities.Section;
import com.pictet.tech.adventure_book.model.enums.GameStatus;
import com.pictet.tech.adventure_book.model.enums.SectionType;
import com.pictet.tech.adventure_book.repository.AdventureBookRepository;
import com.pictet.tech.adventure_book.repository.GameSessionRepository;
import com.pictet.tech.adventure_book.repository.SectionRepository;
import com.pictet.tech.adventure_book.service.player.PlayerService;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class GameSessionService {

  private final AdventureBookRepository adventureBookRepository;
  private final SectionRepository sectionRepository;
  private final PlayerService playerService;
  private final GameSessionRepository gameSessionRepository;
  private final GameSessionMapper mapper;

  public GameSessionDTO startGame(GameStartDTO startDTO) {
    AdventureBook book =
        adventureBookRepository.findById(startDTO.bookId()).orElseThrow(BookNotFoundException::new);
    Section section =
        sectionRepository
            .findByBookIdAndType(book.getId(), SectionType.BEGIN)
            .orElseThrow(() -> new InvalidBookException(List.of("Selected book has no begin")));
    Player player = playerService.getOrRegisterPlayer(startDTO.username());
    GameSession gameSession = new GameSession();
    gameSession.setBook(book);
    gameSession.setCurrentSectionNumber(section.getNumber());
    gameSession.setPlayer(player);
    gameSession.setGameStatus(GameStatus.IN_PROGRESS);
    gameSession.setPlayerHealth(MAX_HEALTH);
    gameSessionRepository.save(gameSession);
    return mapper.map(gameSession, section, null);
  }

  @Transactional(readOnly = true)
  public GameSessionDTO get(UUID gameSessionId) {
    GameSession gameSession = findGameSession(gameSessionId);
    UUID bookId = gameSession.getBook().getId();
    Section section = findSection(bookId, gameSession.getCurrentSectionNumber());
    return mapper.map(gameSession, section, null);
  }

  public GameSessionDTO move(UUID gameSessionId, MoveRequestDTO moveRequestDTO) {
    GameSession gameSession = findGameSession(gameSessionId);
    GameStatus gameStatus = gameSession.getGameStatus();
    if (gameStatus != GameStatus.IN_PROGRESS) {
      throw new InvalidMoveException("Move not possible. Session is " + gameStatus);
    }

    UUID bookId = gameSession.getBook().getId();

    Section section = findSection(bookId, gameSession.getCurrentSectionNumber());
    Option chosenOption =
        section.getOptions().stream()
            .filter(option -> Objects.equals(option.getGotoId(), moveRequestDTO.gotoId()))
            .findFirst()
            .orElseThrow(() ->
                new InvalidMoveException(
                    "Section "
                        + section.getNumber()
                        + " has no option leading towards "
                        + moveRequestDTO.gotoId()));

    Section nextSection = findSection(bookId, chosenOption.getGotoId());
    String consequenceText = applyConsequence(gameSession, chosenOption.getConsequence());
    gameSession.setCurrentSectionNumber(nextSection.getNumber());
    checkGameIsFinished(gameSession, nextSection);
    gameSessionRepository.save(gameSession);
    return mapper.map(gameSession, nextSection, consequenceText);
  }

  public void pause(UUID id) {
    changeStatus(id, GameStatus.IN_PROGRESS, GameStatus.PAUSED);
  }

  public void resume(UUID id) {
    changeStatus(id, GameStatus.PAUSED, GameStatus.IN_PROGRESS);
  }

  private void changeStatus(UUID id, GameStatus currentStatus, GameStatus newStatus) {
    GameSession gameSession = findGameSession(id);
    if (currentStatus != gameSession.getGameStatus()) {
      throw new GameStatusChangeException(
          "Cannot change from " + gameSession.getGameStatus() + " to " + newStatus);
    }
    gameSession.setGameStatus(newStatus);
    gameSessionRepository.save(gameSession);
  }

  private GameSession findGameSession(UUID gameSessionId) {
    return gameSessionRepository
        .findById(gameSessionId)
        .orElseThrow(
            () -> new GameSessionNotFoundException("Session " + gameSessionId + " was not found"));
  }

  private Section findSection(UUID bookId, Integer sectionNumber) {
    return sectionRepository
        .findByBookIdAndNumber(bookId, sectionNumber)
        .orElseThrow(
            () -> new SectionNotFoundException("Section " + sectionNumber + " was not found"));
  }

  private String applyConsequence(GameSession gameSession, Consequence consequence) {
    if (consequence == null) {
      return null;
    }
    switch (consequence.getType()) {
      case LOSE_HEALTH ->
          gameSession.setPlayerHealth(
              Math.max(0, gameSession.getPlayerHealth() - consequence.getValue()));
      case GAIN_HEALTH ->
          gameSession.setPlayerHealth(
              Math.min(MAX_HEALTH, gameSession.getPlayerHealth() + consequence.getValue()));
    }
    return consequence.getText();
  }

  private void checkGameIsFinished(GameSession gameSession, Section section) {
    if (gameSession.getPlayerHealth() <= 0) {
      gameSession.setGameStatus(GameStatus.GAME_OVER);
    } else if (section.getType() == SectionType.END) {
      gameSession.setGameStatus(GameStatus.COMPLETED);
    }
  }
}
