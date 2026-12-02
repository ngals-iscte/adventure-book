package com.pictet.tech.adventure_book.controller;

import com.pictet.tech.adventure_book.model.dto.response.PlayerSessionsDTO;
import com.pictet.tech.adventure_book.model.entities.Player;
import com.pictet.tech.adventure_book.service.player.PlayerService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/adventure/players")
public class PlayerController {

  private final PlayerService playerService;

  @GetMapping
  public ResponseEntity<PlayerSessionsDTO> getPlayerSessions(@NotBlank String username) {
    Player player = playerService.getOrRegisterPlayer(username);
    PlayerSessionsDTO playerSessionsDTO =
        new PlayerSessionsDTO(player.getId(), player.getGameSessionList());
    return new ResponseEntity<>(playerSessionsDTO, HttpStatus.OK);
  }
}
