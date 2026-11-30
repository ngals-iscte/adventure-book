package com.pictet.tech.adventure_book.service.player;

import com.pictet.tech.adventure_book.exception.PlayerNotFoundException;
import com.pictet.tech.adventure_book.exception.UsernameNotAvailableException;
import com.pictet.tech.adventure_book.model.dto.request.PlayerRegisterDTO;
import com.pictet.tech.adventure_book.model.dto.response.PlayerSessionsDTO;
import com.pictet.tech.adventure_book.model.entities.Player;
import com.pictet.tech.adventure_book.repository.PlayerRepository;
import java.util.Locale;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class PlayerService {
  private PlayerRepository playerRepository;

  public void registerPlayer(PlayerRegisterDTO dto) {
    try {
      Player player = new Player();
      player.setUsername(dto.username().trim().toLowerCase(Locale.ROOT));
      playerRepository.save(player);
    } catch (Exception _) {
      throw new UsernameNotAvailableException();
    }
  }

  public PlayerSessionsDTO getPlayer(String username) {
    try {
      return new PlayerSessionsDTO(
          playerRepository.getPlayerByUsername(username).getGameSessionList());
    } catch (Exception _) {
      throw new PlayerNotFoundException();
    }
  }
}
