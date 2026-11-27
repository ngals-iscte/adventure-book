package com.pictet.tech.adventure_book.model.entities;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

@Embeddable
public class Option {
  private String description;
  private Integer gotoId;
  @Embedded private Consequence consequence;
}
