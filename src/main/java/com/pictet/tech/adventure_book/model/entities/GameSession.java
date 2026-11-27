package com.pictet.tech.adventure_book.model.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.util.UUID;

@Entity
public class GameSession {
  @Id @GeneratedValue private UUID id;

  @ManyToOne private AdventureBook book;

  private Integer currentSectionId;
  @ManyToOne private Player player;
}
