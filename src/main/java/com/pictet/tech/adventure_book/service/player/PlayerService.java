package com.pictet.tech.adventure_book.service.player;

import com.pictet.tech.adventure_book.exception.UsernameNotAvailableException;
import com.pictet.tech.adventure_book.model.dto.request.PlayerRegisterDTO;
import com.pictet.tech.adventure_book.model.entities.Player;
import com.pictet.tech.adventure_book.repository.PlayerRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlayerService {
  private final PlayerRepository playerRepository;

  public void registerPlayer(PlayerRegisterDTO dto) {
    registerPlayer(dto.username().trim().toLowerCase(Locale.ROOT));
  }

  public Player getOrRegisterPlayer(String username) {
    String normalizedUsername = username.trim().toLowerCase(Locale.ROOT);
    return playerRepository
        .getPlayerByUsername(normalizedUsername)
        .orElseGet(() -> registerPlayer(normalizedUsername));
  }

  private Player registerPlayer(String username) {
    try {
      Player player = new Player();
      player.setUsername(username);
      playerRepository.save(player);
      return player;
    } catch (Exception _) {
      throw new UsernameNotAvailableException();
    }
  }
}
