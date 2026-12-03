package com.pictet.tech.adventure_book.service.book;

import static org.assertj.core.api.Assertions.assertThat;

import com.pictet.tech.adventure_book.model.dto.request.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.request.ConsequenceDTO;
import com.pictet.tech.adventure_book.model.dto.request.OptionDTO;
import com.pictet.tech.adventure_book.model.dto.request.SectionDTO;
import com.pictet.tech.adventure_book.model.dto.response.BookSummaryDTO;
import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.entities.Consequence;
import com.pictet.tech.adventure_book.model.entities.Option;
import com.pictet.tech.adventure_book.model.entities.Section;
import com.pictet.tech.adventure_book.model.enums.ConsequenceType;
import com.pictet.tech.adventure_book.model.enums.Difficulty;
import com.pictet.tech.adventure_book.model.enums.SectionType;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AdventureBookMapperTest {

  private final AdventureBookMapper mapper = new AdventureBookMapper();

  private static BookImportDTO importOf(Difficulty difficulty, SectionDTO... sections) {
    return new BookImportDTO(
        "The Crystal Caverns", "Evelyn Stormrider", difficulty, Set.of(), List.of(sections));
  }

  @Test
  void mapsTheWholeImportTreeAndRenamesIdAndGotoIdFields() {
    BookImportDTO dto =
        importOf(
            Difficulty.EASY,
            new SectionDTO(
                1,
                "At the entrance",
                SectionType.BEGIN,
                List.of(
                    new OptionDTO("Cross the bridge", 100, null),
                    new OptionDTO(
                        "Squeeze through",
                        200,
                        new ConsequenceDTO(
                            ConsequenceType.LOSE_HEALTH, 4, "You scrape your shoulder")))),
            new SectionDTO(800, "The throne room", SectionType.END, List.of()));

    AdventureBook book = mapper.map(dto);

    assertThat(book.getTitle()).isEqualTo("The Crystal Caverns");
    assertThat(book.getAuthor()).isEqualTo("Evelyn Stormrider");
    assertThat(book.getDifficulty()).isEqualTo(Difficulty.EASY);

    assertThat(book.getSections()).hasSize(2);
    Section first = book.getSections().getFirst();
    assertThat(first.getNumber()).isEqualTo(1);
    assertThat(first.getText()).isEqualTo("At the entrance");
    assertThat(first.getType()).isEqualTo(SectionType.BEGIN);
    assertThat(book.getSections().get(1).getNumber()).isEqualTo(800);

    assertThat(first.getOptions()).hasSize(2);
    Option plain = first.getOptions().getFirst();
    assertThat(plain.getDescription()).isEqualTo("Cross the bridge");
    assertThat(plain.getGotoId()).isEqualTo(100);
    assertThat(plain.getConsequence()).isNull();

    Consequence consequence = first.getOptions().get(1).getConsequence();
    assertThat(consequence.getType()).isEqualTo(ConsequenceType.LOSE_HEALTH);
    assertThat(consequence.getValue()).isEqualTo(4);
    assertThat(consequence.getText()).isEqualTo("You scrape your shoulder");
  }

  @Test
  void everySectionPointsBackToTheBookItBelongsTo() {
    BookImportDTO dto =
        importOf(
            Difficulty.EASY,
            new SectionDTO(1, "a", SectionType.BEGIN, List.of()),
            new SectionDTO(2, "b", SectionType.END, List.of()));

    AdventureBook book = mapper.map(dto);

    assertThat(book.getSections()).allSatisfy(s -> assertThat(s.getBook()).isSameAs(book));
  }

  @Test
  void sectionWithoutOptionsKeyMapsToEmptyOptions() {
    BookImportDTO dto =
        importOf(Difficulty.EASY, new SectionDTO(666, "Dead end", SectionType.NODE, null));

    AdventureBook book = mapper.map(dto);

    assertThat(book.getSections().getFirst().getOptions()).isEmpty();
  }

  @Test
  void missingDifficultyIsKeptAsNullInsteadOfDefaulted() {
    AdventureBook book =
        mapper.map(importOf(null, new SectionDTO(1, "a", SectionType.BEGIN, List.of())));

    assertThat(book.getDifficulty()).isNull();
  }

  @Test
  void summaryExposesBookFieldsAndACopyOfTheCategories() {
    AdventureBook book = new AdventureBook();
    UUID id = UUID.randomUUID();
    book.setId(id);
    book.setTitle("The Prisoner");
    book.setAuthor("Daniel El Fuego");
    book.setDifficulty(Difficulty.HARD);
    book.addCategory("HORROR");

    BookSummaryDTO summary = mapper.mapToSummaryDTO(book);
    assertThat(summary.id()).isEqualTo(id);
    assertThat(summary.title()).isEqualTo("The Prisoner");
    assertThat(summary.author()).isEqualTo("Daniel El Fuego");
    assertThat(summary.difficulty()).isEqualTo(Difficulty.HARD);
    assertThat(summary.categories()).containsExactly("HORROR");
  }
}
