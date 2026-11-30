package com.pictet.tech.adventure_book.controller;

import com.pictet.tech.adventure_book.model.dto.request.PlayerRegisterDTO;
import com.pictet.tech.adventure_book.model.dto.response.PlayerSessionsDTO;
import com.pictet.tech.adventure_book.service.player.PlayerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/adventure/player")
public class PlayerController {

  private PlayerService playerService;

  @PostMapping
  public ResponseEntity<String> registerPlayer(@Valid @RequestBody PlayerRegisterDTO player) {
    playerService.registerPlayer(player);
    return new ResponseEntity<>("Player successfully registered", HttpStatus.OK);
  }

  @GetMapping
  public ResponseEntity<PlayerSessionsDTO> getPlayerSessions(@NotBlank String username) {
    PlayerSessionsDTO playerSessionsDTO = playerService.getPlayer(username);
    return new ResponseEntity<>(playerSessionsDTO, HttpStatus.OK);
  }
}
