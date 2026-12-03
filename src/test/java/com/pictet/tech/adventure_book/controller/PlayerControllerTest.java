package com.pictet.tech.adventure_book.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pictet.tech.adventure_book.model.dto.response.GameSessionSummaryDTO;
import com.pictet.tech.adventure_book.model.dto.response.PlayerSessionsDTO;
import com.pictet.tech.adventure_book.model.enums.GameStatus;
import com.pictet.tech.adventure_book.service.player.PlayerService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PlayerController.class)
class PlayerControllerTest {

  @Autowired private MockMvc mvc;
  @MockitoBean private PlayerService service;

  @Test
  void returnsThePlayerSessionsAndForwardsTheUsernameAsTyped() throws Exception {
    UUID playerId = UUID.randomUUID();
    GameSessionSummaryDTO summary =
        new GameSessionSummaryDTO(UUID.randomUUID(), "The Prisoner", GameStatus.PAUSED, 4);
    when(service.getPlayerSessions("Ana"))
        .thenReturn(new PlayerSessionsDTO(playerId, List.of(summary)));

    mvc.perform(get("/api/adventure/players/Ana"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.playerId").value(playerId.toString()))
        .andExpect(jsonPath("$.gameSessionList.length()").value(1));
  }
}
