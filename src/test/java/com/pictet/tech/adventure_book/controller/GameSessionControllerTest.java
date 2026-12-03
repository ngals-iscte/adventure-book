package com.pictet.tech.adventure_book.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pictet.tech.adventure_book.exception.InvalidMoveException;
import com.pictet.tech.adventure_book.model.dto.request.GameStartDTO;
import com.pictet.tech.adventure_book.model.dto.request.MoveRequestDTO;
import com.pictet.tech.adventure_book.model.dto.response.GameSessionDTO;
import com.pictet.tech.adventure_book.model.dto.response.OptionViewDTO;
import com.pictet.tech.adventure_book.model.dto.response.SectionViewDTO;
import com.pictet.tech.adventure_book.model.enums.GameStatus;
import com.pictet.tech.adventure_book.service.game.GameSessionService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(GameSessionController.class)
class GameSessionControllerTest {

  private final UUID sessionId = UUID.randomUUID();
  private final UUID bookId = UUID.randomUUID();
  @Autowired private MockMvc mvc;
  @MockitoBean private GameSessionService service;

  @Test
  void startingAGameReturnsCreatedWithTheNewSession() throws Exception {
    when(service.startGame(any(GameStartDTO.class))).thenReturn(state());

    mvc.perform(
            post("/api/adventure/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"bookId\":\"" + bookId + "\",\"username\":\"ana\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.gameSessionId").value(sessionId.toString()));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"{}", "{\"bookId\":\"00000000-0000-0000-0000-000000000001\",\"username\":\"  \"}"})
  void startingAGameWithAnInvalidBodyIsRejected(String body) throws Exception {
    mvc.perform(post("/api/adventure/games").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void aMalformedSessionIdIsABadRequest() throws Exception {
    mvc.perform(get("/api/adventure/games/not-a-uuid")).andExpect(status().isBadRequest());
  }

  @Test
  void movingReturnsTheNewState() throws Exception {
    when(service.move(eq(sessionId), any(MoveRequestDTO.class))).thenReturn(state());

    mvc.perform(
            post("/api/adventure/games/{id}/moves", sessionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"gotoId\":20}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.playerHealth").value(10));
  }

  @Test
  void movingWithoutAGotoIdIsRejected() throws Exception {
    mvc.perform(
            post("/api/adventure/games/{id}/moves", sessionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void anIllegalMoveSurfacesAsConflictThroughTheExceptionHandler() throws Exception {
    when(service.move(eq(sessionId), any(MoveRequestDTO.class)))
        .thenThrow(new InvalidMoveException("Move not possible. Session is PAUSED"));

    mvc.perform(
            post("/api/adventure/games/{id}/moves", sessionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"gotoId\":20}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409));
  }

  @Test
  void pauseConfirmsWithAMessage() throws Exception {
    mvc.perform(put("/api/adventure/games/{id}/pause", sessionId))
        .andExpect(status().isOk())
        .andExpect(content().string("Game session paused"));

    verify(service).pause(sessionId);
  }

  @Test
  void resumeConfirmsWithAMessage() throws Exception {
    mvc.perform(put("/api/adventure/games/{id}/resume", sessionId))
        .andExpect(status().isOk())
        .andExpect(content().string("Game session resumed"));

    verify(service).resume(sessionId);
  }

  private GameSessionDTO state() {
    return new GameSessionDTO(
        sessionId,
        10,
        new SectionViewDTO(1, "Start", List.of(new OptionViewDTO("Go", 20))),
        GameStatus.IN_PROGRESS,
        null);
  }
}
