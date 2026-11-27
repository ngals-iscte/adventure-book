package com.pictet.tech.adventure_book.model.entities;

import com.pictet.tech.adventure_book.model.enums.ConsequenceType;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class Consequence {

  @Enumerated(EnumType.STRING)
  private ConsequenceType type;

  private Integer value;
  private String text;
}
