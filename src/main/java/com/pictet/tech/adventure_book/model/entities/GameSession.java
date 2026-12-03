package com.pictet.tech.adventure_book.model.entities;

import com.pictet.tech.adventure_book.model.enums.GameStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class GameSession {
  @Id @GeneratedValue private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  private Player player;

  @ManyToOne(fetch = FetchType.LAZY)
  private AdventureBook book;

  @Enumerated(EnumType.STRING)
  private GameStatus gameStatus;

  private Integer playerHealth;

  private Integer currentSectionNumber;
}
