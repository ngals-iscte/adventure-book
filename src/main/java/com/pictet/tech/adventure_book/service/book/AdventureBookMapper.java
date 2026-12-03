package com.pictet.tech.adventure_book.service.book;

import com.pictet.tech.adventure_book.model.dto.request.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.request.OptionDTO;
import com.pictet.tech.adventure_book.model.dto.request.SectionDTO;
import com.pictet.tech.adventure_book.model.dto.response.BookSummaryDTO;
import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.entities.Consequence;
import com.pictet.tech.adventure_book.model.entities.Option;
import com.pictet.tech.adventure_book.model.entities.Section;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AdventureBookMapper {

  public AdventureBook map(BookImportDTO dto) {
    AdventureBook adventureBook = new AdventureBook();
    adventureBook.setTitle(dto.title());
    adventureBook.setAuthor(dto.author());
    adventureBook.setDifficulty(dto.difficulty());

    List<Section> sections = new ArrayList<>();
    sectionsMapper(dto, sections, adventureBook);
    adventureBook.setSections(sections);

    return adventureBook;
  }

  public BookSummaryDTO mapToSummaryDTO(AdventureBook book) {
    return new BookSummaryDTO(
        book.getId(),
        book.getTitle(),
        book.getAuthor(),
        book.getDifficulty(),
        new HashSet<>(book.getCategories()));
  }

  private void sectionsMapper(BookImportDTO dto, List<Section> sections, AdventureBook book) {
    for (SectionDTO sectionDTO : dto.sections()) {
      Section section = new Section();
      section.setBook(book);
      section.setNumber(sectionDTO.id());
      section.setType(sectionDTO.type());
      section.setText(sectionDTO.text());

      if (sectionDTO.options() != null) {
        List<Option> options = new ArrayList<>();
        optionsMapper(sectionDTO, options);
        section.setOptions(options);
      }

      sections.add(section);
    }
  }

  private void optionsMapper(SectionDTO sectionDTO, List<Option> options) {
    for (OptionDTO optionDTO : sectionDTO.options()) {
      Option option = new Option();
      option.setGotoId(optionDTO.gotoId());
      option.setDescription(optionDTO.description());

      if (optionDTO.consequence() != null) {
        Consequence consequence = new Consequence();
        consequenceMapper(optionDTO, consequence);
        option.setConsequence(consequence);
      }
      options.add(option);
    }
  }

  private void consequenceMapper(OptionDTO optionDTO, Consequence consequence) {
    consequence.setType(optionDTO.consequence().type());
    consequence.setText(optionDTO.consequence().text());
    consequence.setValue(optionDTO.consequence().value());
  }
}
