package com.pictet.tech.adventure_book.controller;

import com.pictet.tech.adventure_book.model.dto.response.PlayerSessionsDTO;
import com.pictet.tech.adventure_book.service.player.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/adventure/players")
public class PlayerController {

  private final PlayerService playerService;

  @GetMapping("/{username}")
  public ResponseEntity<PlayerSessionsDTO> getPlayerSessions(@PathVariable String username) {
    return new ResponseEntity<>(playerService.getPlayerSessions(username), HttpStatus.OK);
  }
}
