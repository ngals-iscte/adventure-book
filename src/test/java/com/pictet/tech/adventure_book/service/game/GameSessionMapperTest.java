package com.pictet.tech.adventure_book.service.game;

import static org.assertj.core.api.Assertions.assertThat;

import com.pictet.tech.adventure_book.model.dto.response.GameSessionDTO;
import com.pictet.tech.adventure_book.model.dto.response.GameSessionSummaryDTO;
import com.pictet.tech.adventure_book.model.dto.response.OptionViewDTO;
import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.entities.Consequence;
import com.pictet.tech.adventure_book.model.entities.GameSession;
import com.pictet.tech.adventure_book.model.entities.Option;
import com.pictet.tech.adventure_book.model.entities.Section;
import com.pictet.tech.adventure_book.model.enums.ConsequenceType;
import com.pictet.tech.adventure_book.model.enums.GameStatus;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GameSessionMapperTest {

  private final GameSessionMapper mapper = new GameSessionMapper();

  private static GameSession session(UUID id, String bookTitle, int health, GameStatus status) {
    AdventureBook book = new AdventureBook();
    book.setTitle(bookTitle);
    GameSession session = new GameSession();
    session.setId(id);
    session.setBook(book);
    session.setPlayerHealth(health);
    session.setGameStatus(status);
    return session;
  }

  private static Section section(int number, String text, Option... options) {
    Section section = new Section();
    section.setNumber(number);
    section.setText(text);
    section.setOptions(List.of(options));
    return section;
  }

  private static Option option(String description, int gotoId, Consequence consequence) {
    Option option = new Option();
    option.setDescription(description);
    option.setGotoId(gotoId);
    option.setConsequence(consequence);
    return option;
  }

  private static Consequence consequence() {
    Consequence consequence = new Consequence();
    consequence.setType(ConsequenceType.LOSE_HEALTH);
    consequence.setValue(7);
    consequence.setText("You twist your ankle");
    return consequence;
  }

  @Test
  void mapsSessionStateCurrentSectionAndLastConsequence() {
    UUID id = UUID.randomUUID();
    GameSession session = session(id, "Crystal Caverns", 7, GameStatus.IN_PROGRESS);
    Section section =
        section(
            100,
            "The bridge creaks",
            option("Crawl across", 300, null),
            option("Jump", 400, consequence()));

    GameSessionDTO dto = mapper.map(session, section, "You twist your ankle");

    assertThat(dto.gameSessionId()).isEqualTo(id);
    assertThat(dto.playerHealth()).isEqualTo(7);
    assertThat(dto.status()).isEqualTo(GameStatus.IN_PROGRESS);
    assertThat(dto.lastConsequence()).isEqualTo("You twist your ankle");
    assertThat(dto.currentSection().number()).isEqualTo(100);
    assertThat(dto.currentSection().text()).isEqualTo("The bridge creaks");
    assertThat(dto.currentSection().options())
        .containsExactly(new OptionViewDTO("Crawl across", 300), new OptionViewDTO("Jump", 400));
  }

  @Test
  void keepsLastConsequenceNullWhenNoneWasApplied() {
    GameSessionDTO dto =
        mapper.map(
            session(UUID.randomUUID(), "Book", 10, GameStatus.IN_PROGRESS),
            section(1, "Start", option("Go", 2, null)),
            null);

    assertThat(dto.lastConsequence()).isNull();
  }

  @Test
  void sectionWithoutOptionsMapsToEmptyOptionList() {
    GameSessionDTO dto =
        mapper.map(
            session(UUID.randomUUID(), "Book", 3, GameStatus.COMPLETED),
            section(800, "The throne room"),
            null);

    assertThat(dto.currentSection().options()).isEmpty();
  }

  @Test
  void summaryExposesBookTitleInsteadOfTheBook() {
    UUID id = UUID.randomUUID();
    GameSession session = session(id, "The Prisoner", 4, GameStatus.PAUSED);

    GameSessionSummaryDTO summary = mapper.mapSummary(session);

    assertThat(summary)
        .isEqualTo(new GameSessionSummaryDTO(id, "The Prisoner", GameStatus.PAUSED, 4));
  }
}
