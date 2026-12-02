package com.pictet.tech.adventure_book.service.player;

import com.pictet.tech.adventure_book.model.entities.Player;
import com.pictet.tech.adventure_book.repository.PlayerRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerService {
  private final PlayerRepository playerRepository;

  @Transactional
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
