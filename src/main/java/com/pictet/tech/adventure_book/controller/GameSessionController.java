package com.pictet.tech.adventure_book.controller;

import com.pictet.tech.adventure_book.model.dto.request.GameStartDTO;
import com.pictet.tech.adventure_book.model.dto.request.MoveRequestDTO;
import com.pictet.tech.adventure_book.model.dto.response.GameSessionDTO;
import com.pictet.tech.adventure_book.service.game.GameSessionService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/adventure/games")
public class GameSessionController {

  private final GameSessionService gameSessionService;

  @PostMapping
  public ResponseEntity<GameSessionDTO> startGame(@Valid @RequestBody GameStartDTO dto) {
    return new ResponseEntity<>(gameSessionService.startGame(dto), HttpStatus.CREATED);
  }

  @GetMapping("/{id}")
  public ResponseEntity<GameSessionDTO> get(@PathVariable UUID id) {
    return new ResponseEntity<>(gameSessionService.get(id), HttpStatus.OK);
  }

  @PostMapping("/{id}/moves")
  public ResponseEntity<GameSessionDTO> move(
      @PathVariable UUID id, @Valid @RequestBody MoveRequestDTO moveRequestDTO) {
    return new ResponseEntity<>(gameSessionService.move(id, moveRequestDTO), HttpStatus.OK);
  }

  @PutMapping("/{id}/pause")
  public ResponseEntity<String> pause(@PathVariable UUID id) {
    gameSessionService.pause(id);
    return new ResponseEntity<>("Game session paused", HttpStatus.OK);
  }

  @PutMapping("/{id}/resume")
  public ResponseEntity<String> resume(@PathVariable UUID id) {
    gameSessionService.resume(id);
    return new ResponseEntity<>("Game session resumed", HttpStatus.OK);
  }
}
