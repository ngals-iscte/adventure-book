package com.pictet.tech.adventure_book.service.player;

import com.pictet.tech.adventure_book.model.dto.response.PlayerSessionsDTO;
import com.pictet.tech.adventure_book.model.entities.Player;
import com.pictet.tech.adventure_book.repository.PlayerRepository;
import com.pictet.tech.adventure_book.service.game.GameSessionMapper;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class PlayerService {
  private final PlayerRepository playerRepository;
  private final GameSessionMapper mapper;

  public PlayerSessionsDTO getPlayerSessions(String username) {
    Player player = getOrRegisterPlayer(username);
    return new PlayerSessionsDTO(
        player.getId(), player.getGameSessionList().stream().map(mapper::mapSummary).toList());
  }

  public Player getOrRegisterPlayer(String username) {
    String normalizedUsername = username.trim().toLowerCase(Locale.ROOT);
    return playerRepository
        .findPlayerByUsername(normalizedUsername)
        .orElseGet(() -> registerPlayer(normalizedUsername));
  }

  private Player registerPlayer(String username) {
    Player player = new Player();
    player.setUsername(username);
    playerRepository.save(player);
    return player;
  }
}
