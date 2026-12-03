package com.pictet.tech.adventure_book.service.player;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pictet.tech.adventure_book.model.dto.response.GameSessionSummaryDTO;
import com.pictet.tech.adventure_book.model.dto.response.PlayerSessionsDTO;
import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.entities.GameSession;
import com.pictet.tech.adventure_book.model.entities.Player;
import com.pictet.tech.adventure_book.model.enums.GameStatus;
import com.pictet.tech.adventure_book.repository.PlayerRepository;
import com.pictet.tech.adventure_book.service.game.GameSessionMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

  @Mock private PlayerRepository playerRepository;

  private PlayerService service;

  private static Player player(UUID id) {
    Player player = new Player();
    player.setId(id);
    player.setUsername("ana");
    return player;
  }

  private static GameSession session(UUID id, Player player) {
    AdventureBook book = new AdventureBook();
    book.setTitle("The Prisoner");
    GameSession session = new GameSession();
    session.setId(id);
    session.setBook(book);
    session.setPlayer(player);
    session.setPlayerHealth(4);
    session.setGameStatus(GameStatus.PAUSED);
    return session;
  }

  @BeforeEach
  void setUp() {
    service = new PlayerService(playerRepository, new GameSessionMapper());
  }

  @ParameterizedTest
  @ValueSource(strings = {"ana", "ANA", "  Ana  ", "aNa"})
  void returnsExistingPlayerRegardlessOfCaseOrSurroundingSpaces(String typed) {
    Player existing = player(UUID.randomUUID());
    when(playerRepository.findPlayerByUsername("ana")).thenReturn(Optional.of(existing));

    Player result = service.getOrRegisterPlayer(typed);

    assertThat(result).isSameAs(existing);
    verify(playerRepository, never()).save(any());
  }

  @Test
  void registersUnknownUsernameInNormalizedForm() {
    when(playerRepository.findPlayerByUsername("ana")).thenReturn(Optional.empty());
    when(playerRepository.save(any(Player.class))).then(returnsFirstArg());

    Player result = service.getOrRegisterPlayer("  ANA ");

    ArgumentCaptor<Player> saved = ArgumentCaptor.forClass(Player.class);
    verify(playerRepository).save(saved.capture());
    assertThat(saved.getValue().getUsername()).isEqualTo("ana");
    assertThat(result.getUsername()).isEqualTo("ana");
  }

  @Test
  void sessionsOfExistingPlayerAreReturnedAsSummaries() {
    UUID playerId = UUID.randomUUID();
    UUID sessionId = UUID.randomUUID();
    Player player = player(playerId);
    player.setGameSessionList(List.of(session(sessionId, player)));
    when(playerRepository.findPlayerByUsername("ana")).thenReturn(Optional.of(player));

    PlayerSessionsDTO result = service.getPlayerSessions("Ana");

    assertThat(result.playerId()).isEqualTo(playerId);
    assertThat(result.gameSessionList())
        .containsExactly(
            new GameSessionSummaryDTO(sessionId, "The Prisoner", GameStatus.PAUSED, 4));
  }

  @Test
  void unknownUsernameIsRegisteredAndGetsAnEmptySessionList() {
    when(playerRepository.findPlayerByUsername("newbie")).thenReturn(Optional.empty());
    when(playerRepository.save(any(Player.class))).then(returnsFirstArg());

    PlayerSessionsDTO result = service.getPlayerSessions("newbie");

    assertThat(result.gameSessionList()).isEmpty();
    verify(playerRepository).save(any(Player.class));
  }
}
