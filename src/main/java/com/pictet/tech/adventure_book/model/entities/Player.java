package com.pictet.tech.adventure_book.model.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.List;
import java.util.UUID;

@Entity
public class Player {
  @Id @GeneratedValue private UUID id;
  private String name;

  @OneToMany(mappedBy = "player")
  private List<GameSession> gameSessionList;
}
