package com.pictet.tech.adventure_book.model.entities;

import com.pictet.tech.adventure_book.model.enums.ConsequenceType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class Consequence {

  @Enumerated(EnumType.STRING)
  private ConsequenceType type;

  @Column(name = "consequence_value")
  private Integer value;

  private String text;
}
