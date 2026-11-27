package com.pictet.tech.adventure_book.model.entities;

import com.pictet.tech.adventure_book.model.enums.SectionType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.util.List;

@Entity
public class Section {
  @Id private Integer id;
  private String text;

  @Enumerated(EnumType.STRING)
  private SectionType type;

  @ElementCollection private List<Option> options;
}
