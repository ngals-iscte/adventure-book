package com.pictet.tech.adventure_book.model.entities;

import com.pictet.tech.adventure_book.model.enums.Difficulty;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.List;
import java.util.UUID;

@Entity
public class AdventureBook {

  @Id @GeneratedValue private UUID id;

  private String title;

  private String author;

  @Enumerated(EnumType.STRING)
  private Difficulty difficulty;

  @OneToMany private List<Section> sections;
}
