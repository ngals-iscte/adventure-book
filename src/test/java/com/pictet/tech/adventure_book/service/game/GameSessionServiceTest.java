package com.pictet.tech.adventure_book.service.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import com.pictet.tech.adventure_book.model.enums.ConsequenceType;
import com.pictet.tech.adventure_book.model.enums.GameStatus;
import com.pictet.tech.adventure_book.model.enums.SectionType;
import com.pictet.tech.adventure_book.repository.AdventureBookRepository;
import com.pictet.tech.adventure_book.repository.GameSessionRepository;
import com.pictet.tech.adventure_book.repository.SectionRepository;
import com.pictet.tech.adventure_book.service.player.PlayerService;
import com.pictet.tech.adventure_book.utils.Constants;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GameSessionServiceTest {

  private final UUID bookId = UUID.randomUUID();
  private final UUID sessionId = UUID.randomUUID();
  @Mock private AdventureBookRepository bookRepository;
  @Mock private SectionRepository sectionRepository;
  @Mock private GameSessionRepository sessionRepository;
  @Mock private PlayerService playerService;
  private GameSessionService service;

  private static Section section(int number, SectionType type, Option... options) {
    Section section = new Section();
    section.setNumber(number);
    section.setType(type);
    section.setText("text " + number);
    section.setOptions(List.of(options));
    return section;
  }

  private static Option option(String description, int gotoId, Consequence consequence) {
    Option option = new Option();
    option.setDescription(description);
    option.setGotoId(gotoId);
    option.setConsequence(consequence);
    return option;
  }

  private static Consequence consequence(ConsequenceType type, int value, String text) {
    Consequence consequence = new Consequence();
    consequence.setType(type);
    consequence.setValue(value);
    consequence.setText(text);
    return consequence;
  }

  @BeforeEach
  void setUp() {
    service =
        new GameSessionService(
            bookRepository,
            sectionRepository,
            playerService,
            sessionRepository,
            new GameSessionMapper());
  }

  @Test
  void startsOnTheBeginSectionWithFullHealthForTheRegisteredPlayer() {
    AdventureBook book = book();
    Section begin = section(1, SectionType.BEGIN, option("Go", 2, null));
    Player player = new Player();
    when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
    when(sectionRepository.findByBookIdAndType(bookId, SectionType.BEGIN))
        .thenReturn(Optional.of(begin));
    when(playerService.getOrRegisterPlayer("ana")).thenReturn(player);

    GameSessionDTO dto = service.startGame(new GameStartDTO("ana", bookId));

    ArgumentCaptor<GameSession> saved = ArgumentCaptor.forClass(GameSession.class);
    verify(sessionRepository).save(saved.capture());
    GameSession session = saved.getValue();
    assertThat(session.getBook()).isSameAs(book);
    assertThat(session.getPlayer()).isSameAs(player);
    assertThat(session.getCurrentSectionNumber()).isEqualTo(1);
    assertThat(session.getPlayerHealth()).isEqualTo(Constants.MAX_HEALTH);
    assertThat(session.getGameStatus()).isEqualTo(GameStatus.IN_PROGRESS);
    assertThat(dto.currentSection().number()).isEqualTo(1);
    assertThat(dto.lastConsequence()).isNull();
  }

  @Test
  void startingAnUnknownBookFailsWithoutCreatingAnything() {
    when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

    assertThrows(
        BookNotFoundException.class, () -> service.startGame(new GameStartDTO("ana", bookId)));

    verifyNoInteractions(playerService);
    verify(sessionRepository, never()).save(any());
  }

  @Test
  void bookWithoutBeginSectionIsRejectedBeforeAPlayerIsRegistered() {
    when(bookRepository.findById(bookId)).thenReturn(Optional.of(book()));
    when(sectionRepository.findByBookIdAndType(bookId, SectionType.BEGIN))
        .thenReturn(Optional.empty());

    assertThrows(
        InvalidBookException.class, () -> service.startGame(new GameStartDTO("ana", bookId)));

    verifyNoInteractions(playerService);
    verify(sessionRepository, never()).save(any());
  }

  @Test
  void getReturnsTheStateAndTheSectionTheSessionIsOn() {
    session(7, GameStatus.PAUSED, 20);
    givenSections(section(20, SectionType.NODE, option("Enter", 200, null)));

    GameSessionDTO dto = service.get(sessionId);

    assertThat(dto.gameSessionId()).isEqualTo(sessionId);
    assertThat(dto.playerHealth()).isEqualTo(7);
    assertThat(dto.status()).isEqualTo(GameStatus.PAUSED);
    assertThat(dto.currentSection().number()).isEqualTo(20);
  }

  @Test
  void getFailsForUnknownSession() {
    when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

    assertThrows(GameSessionNotFoundException.class, () -> service.get(sessionId));
  }

  @Test
  void followingAnOptionWithoutConsequenceMovesTheSessionAndKeepsHealth() {
    GameSession session = session(Constants.MAX_HEALTH, GameStatus.IN_PROGRESS, 1);
    givenSections(
        section(1, SectionType.BEGIN, option("Search", 20, null)),
        section(20, SectionType.NODE, option("Back", 1, null)));

    GameSessionDTO dto = service.move(sessionId, new MoveRequestDTO(20));

    assertThat(session.getCurrentSectionNumber()).isEqualTo(20);
    assertThat(session.getPlayerHealth()).isEqualTo(Constants.MAX_HEALTH);
    assertThat(session.getGameStatus()).isEqualTo(GameStatus.IN_PROGRESS);
    assertThat(dto.currentSection().number()).isEqualTo(20);
    assertThat(dto.lastConsequence()).isNull();
    verify(sessionRepository).save(session);
  }

  @ParameterizedTest(name = "health {0} losing {1} -> health {2}, {3}")
  @CsvSource({"10,4,6,IN_PROGRESS", "4,4,0,GAME_OVER", "3,7,0,GAME_OVER"})
  void loseHealthConsequenceReducesHealthAndNeverGoesBelowZero(
      int startHealth, int loss, int expectedHealth, GameStatus expectedStatus) {
    GameSession session = session(startHealth, GameStatus.IN_PROGRESS, 20);
    givenSections(
        section(
            20,
            SectionType.NODE,
            option(
                "Enter",
                200,
                consequence(ConsequenceType.LOSE_HEALTH, loss, "You scrape your shoulder"))),
        section(200, SectionType.NODE, option("On", 1, null)));

    GameSessionDTO dto = service.move(sessionId, new MoveRequestDTO(200));

    assertThat(session.getPlayerHealth()).isEqualTo(expectedHealth);
    assertThat(session.getGameStatus()).isEqualTo(expectedStatus);
    assertThat(dto.lastConsequence()).isEqualTo("You scrape your shoulder");
  }

  @ParameterizedTest(name = "health {0} gaining {1} -> health {2}")
  @CsvSource({"5,3,8", "9,3,10", "10,2,10"})
  void gainHealthConsequenceIsCappedAtFullHealth(int startHealth, int gain, int expectedHealth) {
    GameSession session = session(startHealth, GameStatus.IN_PROGRESS, 300);
    givenSections(
        section(
            300,
            SectionType.NODE,
            option("Rest", 700, consequence(ConsequenceType.GAIN_HEALTH, gain, "You feel better"))),
        section(700, SectionType.NODE, option("On", 600, null)));

    service.move(sessionId, new MoveRequestDTO(700));

    assertThat(session.getPlayerHealth()).isEqualTo(expectedHealth);
  }

  @Test
  void reachingAnEndWithHealthLeftCompletesTheAdventure() {
    GameSession session = session(Constants.MAX_HEALTH, GameStatus.IN_PROGRESS, 500);
    givenSections(
        section(500, SectionType.NODE, option("Enter the passage", 800, null)),
        section(800, SectionType.END));

    service.move(sessionId, new MoveRequestDTO(800));

    assertThat(session.getGameStatus()).isEqualTo(GameStatus.COMPLETED);
  }

  @Test
  void dyingOnTheMoveIntoAnEndIsGameOverNotCompleted() {
    GameSession session = session(3, GameStatus.IN_PROGRESS, 600);
    givenSections(
        section(
            600,
            SectionType.NODE,
            option(
                "Swim", 1000, consequence(ConsequenceType.LOSE_HEALTH, 5, "The water chills you"))),
        section(1000, SectionType.END));

    service.move(sessionId, new MoveRequestDTO(1000));

    assertThat(session.getPlayerHealth()).isZero();
    assertThat(session.getGameStatus()).isEqualTo(GameStatus.GAME_OVER);
  }

  @Test
  void optionThatDoesNotExistInTheCurrentSectionIsRejectedAndNothingChanges() {
    GameSession session = session(Constants.MAX_HEALTH, GameStatus.IN_PROGRESS, 1);
    givenSections(section(1, SectionType.BEGIN, option("Search", 20, null)));

    assertThrows(
        InvalidMoveException.class, () -> service.move(sessionId, new MoveRequestDTO(800)));

    assertThat(session.getCurrentSectionNumber()).isEqualTo(1);
    verify(sessionRepository, never()).save(any());
  }

  @ParameterizedTest
  @EnumSource(value = GameStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "IN_PROGRESS")
  void moveIsRejectedUnlessTheSessionIsInProgress(GameStatus status) {
    session(Constants.MAX_HEALTH, status, 1);

    assertThrows(InvalidMoveException.class, () -> service.move(sessionId, new MoveRequestDTO(20)));

    verifyNoInteractions(sectionRepository);
    verify(sessionRepository, never()).save(any());
  }

  @Test
  void missingDestinationSectionFailsBeforeTheConsequenceIsApplied() {
    GameSession session = session(Constants.MAX_HEALTH, GameStatus.IN_PROGRESS, 20);
    givenSections(
        section(
            20,
            SectionType.NODE,
            option("Enter", 999, consequence(ConsequenceType.LOSE_HEALTH, 4, "Ouch"))));
    when(sectionRepository.findByBookIdAndNumber(bookId, 999)).thenReturn(Optional.empty());

    assertThrows(
        SectionNotFoundException.class, () -> service.move(sessionId, new MoveRequestDTO(999)));

    assertThat(session.getPlayerHealth()).isEqualTo(Constants.MAX_HEALTH);
    assertThat(session.getCurrentSectionNumber()).isEqualTo(20);
    verify(sessionRepository, never()).save(any());
  }

  @Test
  void moveFailsForUnknownSession() {
    when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

    assertThrows(
        GameSessionNotFoundException.class, () -> service.move(sessionId, new MoveRequestDTO(20)));
  }

  @Test
  void pausingAnActiveSessionSavesItAsPaused() {
    GameSession session = session(Constants.MAX_HEALTH, GameStatus.IN_PROGRESS, 1);

    service.pause(sessionId);

    assertThat(session.getGameStatus()).isEqualTo(GameStatus.PAUSED);
    verify(sessionRepository).save(session);
  }

  @Test
  void resumingAPausedSessionSavesItAsInProgress() {
    GameSession session = session(Constants.MAX_HEALTH, GameStatus.PAUSED, 1);

    service.resume(sessionId);

    assertThat(session.getGameStatus()).isEqualTo(GameStatus.IN_PROGRESS);
    verify(sessionRepository).save(session);
  }

  @ParameterizedTest
  @EnumSource(value = GameStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "IN_PROGRESS")
  void onlyAnInProgressSessionCanBePaused(GameStatus status) {
    GameSession session = session(Constants.MAX_HEALTH, status, 1);

    assertThrows(GameStatusChangeException.class, () -> service.pause(sessionId));

    assertThat(session.getGameStatus()).isEqualTo(status);
    verify(sessionRepository, never()).save(any());
  }

  @ParameterizedTest
  @EnumSource(value = GameStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "PAUSED")
  void onlyAPausedSessionCanBeResumed(GameStatus status) {
    GameSession session = session(Constants.MAX_HEALTH, status, 1);

    assertThrows(GameStatusChangeException.class, () -> service.resume(sessionId));

    assertThat(session.getGameStatus()).isEqualTo(status);
    verify(sessionRepository, never()).save(any());
  }

  @Test
  void pauseFailsForUnknownSession() {
    when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

    assertThrows(GameSessionNotFoundException.class, () -> service.pause(sessionId));
  }

  private AdventureBook book() {
    AdventureBook book = new AdventureBook();
    book.setId(bookId);
    book.setTitle("The Crystal Caverns");
    return book;
  }

  private GameSession session(int health, GameStatus status, int currentSection) {
    GameSession session = new GameSession();
    session.setId(sessionId);
    session.setBook(book());
    session.setPlayerHealth(health);
    session.setGameStatus(status);
    session.setCurrentSectionNumber(currentSection);
    when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
    return session;
  }

  private void givenSections(Section... sections) {
    for (Section s : sections) {
      when(sectionRepository.findByBookIdAndNumber(bookId, s.getNumber()))
          .thenReturn(Optional.of(s));
    }
  }
}
