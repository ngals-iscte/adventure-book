package com.pictet.tech.adventure_book.service.book;

import com.pictet.tech.adventure_book.exception.InvalidBookException;
import com.pictet.tech.adventure_book.model.dto.request.BookImportDTO;
import com.pictet.tech.adventure_book.model.dto.request.OptionDTO;
import com.pictet.tech.adventure_book.model.dto.request.SectionDTO;
import com.pictet.tech.adventure_book.model.enums.SectionType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class AdventureBookValidator {
  public void validate(BookImportDTO dto) {
    List<String> errors = new ArrayList<>();
    Set<Integer> ids = new HashSet<>();

    int beginCounter = 0;
    boolean hasEnd = false;

    for (SectionDTO s : dto.sections()) {
      if (!ids.add(s.id())) {
        errors.add("Duplicate section id " + s.id());
      }
      switch (s.type()) {
        case BEGIN -> beginCounter++;
        case END -> hasEnd = true;
        default -> {}
      }
    }

    if (beginCounter != 1) {
      errors.add("Book must have exactly one BEGIN section, found " + beginCounter);
    }

    if (!hasEnd) {
      errors.add("Book must have at least one END section");
    }

    for (SectionDTO s : dto.sections()) {
      if (s.type() != SectionType.END && s.options().isEmpty())
        errors.add("Section " + s.id() + " is not an END but has no options");
      for (OptionDTO o : s.options()) {
        if (!ids.contains(o.gotoId()))
          errors.add("Section " + s.id() + " points to unknown section " + o.gotoId());
      }
    }

    if (!errors.isEmpty()) throw new InvalidBookException(errors);
  }
}
